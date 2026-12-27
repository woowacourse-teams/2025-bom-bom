DELETE FROM league_week;

DELETE FROM league_member;

DELETE FROM league_group;

DELETE FROM member_league;

UPDATE shedlock
SET lock_until = DATE_ADD(NOW(3), INTERVAL 1 DAY)
WHERE name = 'open_league_week';
