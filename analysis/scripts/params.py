from pjyk_analysis.data import load_mappings
from pjyk_analysis.stats import platform_params

if __name__ == '__main__':
    print(platform_params(load_mappings()).to_string())
