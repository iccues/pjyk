import pandas

from pjyk_analysis.config import PLATFORMS, PRIOR_STRENGTH

PERCENTILES = [0.01, 0.1, 0.25, 0.5, 0.75, 0.9, 0.99]


def describe(mappings: pandas.DataFrame, column: str) -> pandas.DataFrame:
    """按平台统计某列正数值的分布。"""
    valid = mappings[mappings[column] > 0]
    table = valid.groupby("platform")[column].describe(percentiles=PERCENTILES).T
    return table.reindex(columns=PLATFORMS)


def score_params(raw_score: pandas.Series, rating_count: pandas.Series,
                 prior_strength: float | None) -> tuple[float, float]:
    """计算正数评分的均值和标准差；有先验强度时，均值取平滑后评分均值恰好等于先验均值的解，标准差按平滑后的评分统计。"""
    if prior_strength is None:
        score = raw_score[raw_score > 0]
        return score.mean(), score.std()

    valid = (raw_score > 0) & rating_count.notna()
    score = raw_score[valid]
    count = rating_count[valid].clip(lower=0)
    weight = count / (count + prior_strength)
    mean = (weight * score).sum() / weight.sum()
    smoothed = weight * score + (1 - weight) * mean
    return mean, smoothed.std()


def platform_params(mappings: pandas.DataFrame) -> pandas.DataFrame:
    """计算各平台的关注人数中位数（保留 1 位小数）、评分均值和标准差（保留 3 位小数），列名与 application.yml 的配置键一致。"""
    rows = {}
    for platform in PLATFORMS:
        group = mappings[mappings["platform"] == platform]
        member_count = group["member_count"]
        mean, std = score_params(group["raw_score"], group["rating_count"], PRIOR_STRENGTH.get(platform))
        rows[platform] = {
            "popularity-median": round(member_count[member_count > 0].median(), 1),
            "score-mean": round(mean, 3),
            "score-std": round(std, 3),
        }
    return pandas.DataFrame.from_dict(rows, orient="index")
