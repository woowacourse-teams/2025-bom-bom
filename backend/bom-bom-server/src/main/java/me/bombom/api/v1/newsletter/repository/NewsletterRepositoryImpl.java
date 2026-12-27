package me.bombom.api.v1.newsletter.repository;

import static me.bombom.api.v1.newsletter.domain.QCategory.category;
import static me.bombom.api.v1.newsletter.domain.QCategoryTranslation.categoryTranslation;
import static me.bombom.api.v1.newsletter.domain.QNewsletter.newsletter;
import static me.bombom.api.v1.newsletter.domain.QNewsletterDetail.newsletterDetail;
import static me.bombom.api.v1.newsletter.domain.QNewsletterTranslation.newsletterTranslation;
import static me.bombom.api.v1.subscribe.domain.QNewsletterSubscriptionCount.newsletterSubscriptionCount;
import static me.bombom.api.v1.subscribe.domain.QSubscribe.subscribe;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.bombom.api.v1.common.CountryCode;
import me.bombom.api.v1.common.Language;
import me.bombom.api.v1.newsletter.domain.NewsletterPublicationStatus;
import me.bombom.api.v1.newsletter.dto.NewsletterResponse;
import me.bombom.api.v1.newsletter.dto.QNewsletterResponse;

@RequiredArgsConstructor
public class NewsletterRepositoryImpl implements CustomNewsletterRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<NewsletterResponse> findNewslettersInfo(
            Long memberId,
            boolean includeSuspended,
            LocalDate suspendedHiddenThresholdDate,
            Language language,
            CountryCode publicationCountry
    ) {
        BooleanExpression publicationStatusCondition = createStatusCondition(includeSuspended, suspendedHiddenThresholdDate);
        BooleanExpression isSubscribedCondition = createIsSubscribedCondition(memberId);

        JPAQuery<NewsletterResponse> query = jpaQueryFactory
                .select(new QNewsletterResponse(
                        newsletter.id,
                        newsletterTranslation.name.coalesce(newsletter.name),
                        newsletter.imageUrl,
                        newsletterTranslation.description.coalesce(newsletter.description),
                        newsletterDetail.subscribeUrl,
                        category.id,
                        category.name,
                        categoryTranslation.name,
                        newsletter.status,
                        newsletter.source,
                        newsletter.publicationCountry,
                        isSubscribedCondition
                ))
                .from(newsletter)
                .join(newsletterDetail).on(newsletterDetail.id.eq(newsletter.detailId))
                .leftJoin(newsletterTranslation).on(newsletterTranslation.newsletterId.eq(newsletter.id)
                        .and(language == Language.KO ? Expressions.FALSE : newsletterTranslation.language.eq(language.code())))
                .leftJoin(newsletterSubscriptionCount).on(newsletterSubscriptionCount.newsletterId.eq(newsletter.id))
                .join(category).on(category.id.eq(newsletter.categoryId))
                .leftJoin(categoryTranslation).on(categoryTranslation.categoryId.eq(category.id)
                        .and(language == Language.KO ? Expressions.FALSE : categoryTranslation.language.eq(language.code())))
                .where(
                        publicationStatusCondition,
                        publicationCountry == null ? null : newsletter.publicationCountry.eq(publicationCountry.value())
                )
                .orderBy(
                        newsletterSubscriptionCount.total.coalesce(0).desc(),
                        newsletter.name.asc()
                );

        if (memberId != null) {
            query.leftJoin(subscribe)
                    .on(subscribe.newsletterId.eq(newsletter.id)
                                    .and(subscribe.memberId.eq(memberId)));
        }

        return query.fetch();
    }

    private BooleanExpression createStatusCondition(
            boolean includeSuspended,
            LocalDate suspendedHiddenThresholdDate
    ) {
        BooleanExpression activeOnly = newsletter.status.eq(NewsletterPublicationStatus.ACTIVE);
        if (!includeSuspended) {
            return activeOnly;
        }

        BooleanExpression suspendedVisibleCondition = newsletter.status.eq(NewsletterPublicationStatus.SUSPENDED)
                .and(newsletter.suspendedAt.isNull()
                        .or(newsletter.suspendedAt.goe(suspendedHiddenThresholdDate)));
        return activeOnly.or(suspendedVisibleCondition);
    }

    private BooleanExpression createIsSubscribedCondition(Long memberId) {
        if (memberId == null) {
            return Expressions.FALSE;
        }
        return subscribe.id.isNotNull();
    }
}
