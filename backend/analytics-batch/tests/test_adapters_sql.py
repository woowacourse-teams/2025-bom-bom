import re
from pathlib import Path

from analytics_batch import core
from analytics_batch.adapters import BigQuerySink


def sink():
    return BigQuerySink(project="p", location="l", raw_dataset="raw", core_dataset="core", session=object())


def test_replace_sql_swaps_core_with_one_run():
    sql = sink().replace_sql(core.SUBSCRIBE)

    assert sql.startswith("CREATE OR REPLACE TABLE `p.core.subscribe`\nCLUSTER BY member_id\nAS\n")
    assert "FROM `p.raw.subscribe`\nWHERE _run_id = @run_id" in sql
    assert "PARTITION BY" not in sql
    assert "SELECT id, member_id, newsletter_id, status, created_at, updated_at, _run_id, _extracted_at" in sql


def test_core_ddl_keeps_partition_for_incremental_tables():
    ddl = sink().core_ddl(core.ARTICLE)

    assert ddl.endswith(")\nPARTITION BY DATE(arrived_date_time)\nCLUSTER BY member_id")
    assert "contents" not in ddl


def test_core_ddl_for_existing_table_is_unchanged():
    ddl = sink().core_ddl(core.ARTICLE_READ_HISTORY)

    assert ddl.endswith("_extracted_at TIMESTAMP\n)\nPARTITION BY DATE(read_at)\nCLUSTER BY member_id")


def test_continue_reading_tables_keep_only_member_and_streak_columns():
    daily = sink().core_ddl(core.CONTINUE_READING_DAILY_RESULT)
    realtime = sink().replace_sql(core.CONTINUE_READING_REALTIME)

    assert "result_date DATE" in daily and daily.endswith(")\nCLUSTER BY member_id")
    assert core.CONTINUE_READING_SHIELD_HISTORY.mode == core.INCREMENTAL
    assert core.CONTINUE_READING_REALTIME.mode == core.SNAPSHOT
    assert "SELECT id, member_id, day_count, max_day_count, updated_at, _run_id, _extracted_at" in realtime


LEAGUE_TABLES = ("league_week", "league_group", "league_member", "member_league", "league_demotion_notification")


def test_league_tables_are_replaced_as_a_whole():
    for name in LEAGUE_TABLES:
        assert core.TABLES[name].mode == core.SNAPSHOT, name

    sql = sink().replace_sql(core.LEAGUE_MEMBER)

    assert sql.startswith("CREATE OR REPLACE TABLE `p.core.league_member`\nCLUSTER BY member_id\nAS\n")
    assert "daily_read_counts" in sql and "result_checked_at" in sql


def test_newsletter_ranking_is_merged_so_core_keeps_dates_the_source_deletes():
    ddl = sink().core_ddl(core.NEWSLETTER_RANKING)
    merge = sink().merge_sql(core.NEWSLETTER_RANKING)

    assert core.TABLES["newsletter_ranking"].mode == core.INCREMENTAL
    assert "ranked_date DATE" in ddl and ddl.endswith(")\nCLUSTER BY ranked_date")
    assert "ON t.id = s.id" in merge
    assert "DELETE" not in merge and "NOT MATCHED BY SOURCE" not in merge


def test_league_views_merge_the_old_aurora_name():
    mart = Path(__file__).parents[1] / "sql" / "mart"
    league = (mart / "league.sql").read_text()
    usage = (mart / "ranking_usage_daily.sql").read_text()

    assert "IF(g.tier = 'VIBRANIUM', 'AURORA', g.tier) AS tier" in league
    assert "STRUCT(7, 'AURORA', '오로라')" in league and "비브라늄" not in league
    assert "c.label = 'VIBRANIUM', 'AURORA', c.label) AS label" in usage


def test_pending_grants_cover_exactly_the_columns_the_batch_reads():
    path = Path(__file__).parents[1] / "sql" / "grants" / "analytics_ro_pending_grants.sql"
    grants = {
        table: [column.strip() for column in columns.split(",")]
        for columns, table in re.findall(
            r"^GRANT SELECT \(([^)]+)\)\s+ON bombom\.(\w+) TO 'analytics_ro'@'10\.0\.%';", path.read_text(), re.M
        )
    }

    assert set(grants) == {
        *LEAGUE_TABLES,
        "continue_reading_daily_result",
        "continue_reading_shield_history",
        "continue_reading_realtime",
        "newsletter_ranking",
    }
    for table, columns in grants.items():
        assert columns == core.TABLES[table].column_names, table
