ALTER TABLE mapping
    ADD COLUMN rating_count BIGINT,
    ADD COLUMN member_count BIGINT;

ALTER TABLE mapping_metric_history
    ADD COLUMN rating_count BIGINT,
    ADD COLUMN member_count BIGINT;

-- 用原始热度回填 Bangumi 和 MyAnimeList 的评分人数。
UPDATE mapping
SET rating_count = CAST(raw_popularity AS BIGINT)
WHERE platform IN ('Bangumi', 'MyAnimeList');

UPDATE mapping_metric_history
SET rating_count = CAST(raw_popularity AS BIGINT)
WHERE platform IN ('Bangumi', 'MyAnimeList');

-- 用原始热度回填 AniList 和 Filmarks 的关注人数。
UPDATE mapping
SET member_count = CAST(raw_popularity AS BIGINT)
WHERE platform IN ('AniList', 'Filmarks');

UPDATE mapping_metric_history
SET member_count = CAST(raw_popularity AS BIGINT)
WHERE platform IN ('AniList', 'Filmarks');
