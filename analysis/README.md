# pjyk-analysis

`pjyk-analysis` 是有希计划的数据分析模块，直接连接 PostgreSQL 读取动画和映射数据，统计各平台的评分与关注人数，计算服务端 `application.yml` 所需的平台参数，并提供供 AI 查询数据用的只读 SQL 入口。

## 技术栈

- Python 3.14+
- pandas
- SQLAlchemy

## 快速开始

复制 `.env.example` 为 `.env` 并配置 `DB_URL`，未配置时连接 `postgresql://postgres:postgres@localhost:5432/pjyk`。

安装依赖

```bash
cd analysis
uv sync
```

## 脚本

```bash
# 各平台原始评分、评分人数和关注人数的分布
uv run python scripts/describe.py

# 各平台的关注人数中位数、评分均值和标准差，对应 application.yml 中的 popularity-median、score-mean、score-std
uv run python scripts/params.py

# 执行标准输入中的一条只读 SQL，以 CSV 输出全部结果（供 AI 查询数据使用）
uv run python scripts/sql.py <<'SQL'
SELECT platform, count(*)
FROM mapping
GROUP BY platform
SQL
```

## 结构

- `config.py`：参与统计的平台和评分先验强度
- `data.py`：数据库连接和映射查询
- `stats.py`：分布和平台参数的统计

## 说明

- 数据库会话默认只读（`default_transaction_read_only=on`），单条语句超时 60 秒，`sql.py` 不提交事务；这只能防止误操作，需要严格只读时应在 `.env` 中使用只有查询权限的数据库账号
- 统计只包含 `review_status = 'APPROVED'` 的动画，评分、评分人数和关注人数只统计正数
- 评分先验强度在 `config.py` 的 `PRIOR_STRENGTH` 中，需与 `application.yml` 的 `score-prior-strength` 保持一致；配置了先验强度的平台，评分均值取平滑后评分均值恰好等于先验均值的解，标准差按平滑后的评分统计
