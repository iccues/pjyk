import os
from functools import cache

import pandas
from dotenv import load_dotenv
from sqlalchemy import Engine, create_engine

DEFAULT_DB_URL = "postgresql://postgres:postgres@localhost:5432/pjyk"

# 单条语句的超时时间
STATEMENT_TIMEOUT = "60s"


@cache
def get_engine() -> Engine:
    """按 .env 或环境变量中的 DB_URL 创建数据库连接，会话默认只读并限制单条语句的执行时间。"""
    load_dotenv()
    return create_engine(
        os.getenv("DB_URL") or DEFAULT_DB_URL,
        connect_args={"options": f"-c default_transaction_read_only=on -c statement_timeout={STATEMENT_TIMEOUT}"},
    )


def load_mappings() -> pandas.DataFrame:
    """读取已审核动画的全部映射，每个映射一行。"""
    query = """
    SELECT m.anime_id, m.platform, m.raw_score, m.rating_count, m.member_count
    FROM mapping m
    JOIN anime a ON a.anime_id = m.anime_id
    WHERE a.review_status = 'APPROVED'
    """
    return pandas.read_sql(query, get_engine())
