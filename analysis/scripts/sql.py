import sys

import pandas

from pjyk_analysis.data import get_engine

if __name__ == '__main__':
    # 原样执行标准输入中的 SQL，以 CSV 输出全部结果
    with get_engine().connect() as connection:
        result = connection.execution_options(no_parameters=True).exec_driver_sql(sys.stdin.read())
        pandas.DataFrame(result.fetchall(), columns=list(result.keys())).to_csv(sys.stdout, index=False)
