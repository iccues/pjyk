import pandas
from pjyk_analysis.engine import engine


def get_platform_score(platform: str) -> pandas.DataFrame:
    """读取指定平台的原始评分。"""
    query = """
    SELECT m.raw_score
    FROM mapping m
    JOIN public.anime a ON a.anime_id = m.anime_id
    WHERE m.platform = %(platform)s
      AND a.review_status = 'APPROVED'
    """
    return pandas.read_sql(query, engine, params={"platform": platform})

def get_platform_popularity(platform: str) -> pandas.DataFrame:
    """读取指定平台的关注人数。"""
    query = """
    SELECT m.member_count
    FROM mapping m
    JOIN public.anime a ON a.anime_id = m.anime_id
    WHERE m.platform = %(platform)s
      AND a.review_status = 'APPROVED'
    """
    return pandas.read_sql(query, engine, params={"platform": platform})

def get_score_data() -> pandas.DataFrame:
    """读取每部动画跨平台的评分数据。"""
    query = """
    SELECT
        a.anime_id,
        MAX(CASE WHEN m.platform = 'Bangumi' THEN m.raw_score END) as bangumi,
        MAX(CASE WHEN m.platform = 'AniList' THEN m.raw_score END) as anilist,
        MAX(CASE WHEN m.platform = 'MyAnimeList' THEN m.raw_score END) as myanimelist,
        MAX(CASE WHEN m.platform = 'Filmarks' THEN m.raw_score END) as filmarks
    FROM anime a
    JOIN mapping m ON a.anime_id = m.anime_id
    WHERE a.review_status = 'APPROVED'
    GROUP BY a.anime_id
    """
    df = pandas.read_sql(query, engine)
    return df.dropna()

def get_popularity_data() -> pandas.DataFrame:
    """读取每部动画跨平台的关注人数。"""
    query = """
    SELECT
        a.anime_id,
        MAX(CASE WHEN m.platform = 'Bangumi' THEN m.member_count END) as bangumi,
        MAX(CASE WHEN m.platform = 'AniList' THEN m.member_count END) as anilist,
        MAX(CASE WHEN m.platform = 'MyAnimeList' THEN m.member_count END) as myanimelist,
        MAX(CASE WHEN m.platform = 'Filmarks' THEN m.member_count END) as filmarks
    FROM anime a
    JOIN mapping m ON a.anime_id = m.anime_id
    WHERE a.review_status = 'APPROVED'
    GROUP BY a.anime_id
    """
    df = pandas.read_sql(query, engine)
    return df.dropna()
