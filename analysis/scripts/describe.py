from pjyk_analysis.data import load_mappings
from pjyk_analysis.stats import describe


def format_number(value: float) -> str:
    return f"{value:,.0f}" if float(value).is_integer() else f"{value:,.3f}"


if __name__ == '__main__':
    mappings = load_mappings()
    tables = {
        "原始评分": describe(mappings, "raw_score"),
        "评分人数": describe(mappings, "rating_count"),
        "关注人数": describe(mappings, "member_count"),
    }
    for title, table in tables.items():
        print(f"\n== {title} ==")
        print(table.to_string(float_format=format_number))
