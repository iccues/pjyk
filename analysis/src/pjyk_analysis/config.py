# 参与统计的平台，与数据库中的 mapping.platform 一致
PLATFORMS = ["Bangumi", "AniList", "MyAnimeList", "Filmarks"]

# 各平台的评分先验强度，需与 application.yml 中的 score-prior-strength 一致
PRIOR_STRENGTH = {"Bangumi": 50, "Filmarks": 30}
