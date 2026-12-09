-- 删除原始热度和归一化热度，新增热度列。
ALTER TABLE mapping
    DROP COLUMN raw_popularity,
    DROP COLUMN normalized_popularity,
    ADD COLUMN popularity DOUBLE PRECISION;

ALTER TABLE mapping_metric_history
    DROP COLUMN raw_popularity;
