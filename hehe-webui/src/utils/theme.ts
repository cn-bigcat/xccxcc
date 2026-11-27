import { CacheTheme } from "@/constants/cacheKey";
import { themeSetting } from "@/constants/config";
import { EMitt, EThemeSetting } from "@/constants/enum";
import { IFunction, IObject } from "@/types/interface";
import { getCache, setCache } from "./cache";
import emits from "./emits";
import chalkCss from "element-plus/theme-chalk/index.css?inline";

const themeModeTokens: IObject<IObject<string>> = {
  light: {
    "--hh-bg-page": "#f0f2f5",
    "--hh-bg-container": "#ffffff",
    "--hh-bg-elevated": "#ffffff",
    "--hh-bg-overlay": "#ffffff",
    "--hh-bg-muted": "#f5f7fa",
    "--hh-bg-hover": "rgba(0, 0, 0, 0.04)",
    "--hh-border-color": "#f0f0f0",
    "--hh-border-color-light": "#f4f4f4",
    "--hh-text-primary": "#595959",
    "--hh-text-secondary": "#8c8c8c",
    "--hh-text-emphasis": "#262626",
    "--hh-shadow-color": "rgba(0, 0, 0, 0.08)",
    "--hh-scrollbar-thumb": "hsla(0, 0%, 54.9%, 0.3)",
    "--hh-scrollbar-thumb-hover": "hsla(0, 0%, 54.9%, 0.5)",
    "--hh-mask-bg": "#ffffff"
  },
  dark: {
    "--hh-bg-page": "#14181f",
    "--hh-bg-container": "#1c222b",
    "--hh-bg-elevated": "#232b36",
    "--hh-bg-overlay": "#263238",
    "--hh-bg-muted": "#202833",
    "--hh-bg-hover": "rgba(255, 255, 255, 0.08)",
    "--hh-border-color": "#2e3947",
    "--hh-border-color-light": "#364252",
    "--hh-text-primary": "rgba(255, 255, 255, 0.82)",
    "--hh-text-secondary": "rgba(255, 255, 255, 0.56)",
    "--hh-text-emphasis": "#ffffff",
    "--hh-shadow-color": "rgba(0, 0, 0, 0.35)",
    "--hh-scrollbar-thumb": "rgba(255, 255, 255, 0.24)",
    "--hh-scrollbar-thumb-hover": "rgba(255, 255, 255, 0.34)",
    "--hh-mask-bg": "#14181f"
  }
};

/**
 * 取主题设置缓存
 * @returns
 */
export const getThemeConfigCache = (): IObject => {
  const cache = getCache(CacheTheme, {}, {});
  return { ...themeSetting, ...cache };
};

/**
 * 取主题设置缓存
 * @param key
 * @param config
 * @returns
 */
export const getThemeConfigCacheByKey = (
  key: EThemeSetting,
  config?: IObject
): string | boolean | number => {
  config = config || getCache(CacheTheme, {}, {});
  return config ? config[key] ?? themeSetting[key] : themeSetting[key];
};

/**
 * 生成主题设置样式名称
 * @param config
 * @returns
 */
export const getThemeConfigToClass = (config: IObject = {}): IObject<string> => {
  const cl: IObject<string> = {};
  Object.keys(config).forEach((x) => {
    cl[x] = `ui-${x}-${config[x]}`;
  });
  return cl;
};

/**
 * 主题设置到缓存
 * @param key
 * @param value
 */
export const setThemeConfigToCache = (
  key: EThemeSetting,
  value: string | boolean | number
): void => {
  const theme = getCache(CacheTheme, {}, {});
  setCache(CacheTheme, { ...theme, [key]: value });
};

/**
 * 设置主题色
 * @param key
 * @param value
 */
export const setThemeColor = (key: string, value: string): void => {
  const root = document.documentElement;
  const body = document.body;
  const targets = [root, body].filter(Boolean) as HTMLElement[];
  const themeColor = value.startsWith("#") ? value : `#${value}`;
  const tintColor = (color: string, tint: number): string => {
    const red = parseInt(color.slice(1, 3), 16);
    const green = parseInt(color.slice(3, 5), 16);
    const blue = parseInt(color.slice(5, 7), 16);
    const tintChannel = (channel: number) => Math.round(channel + (255 - channel) * tint);
    const toHex = (channel: number) => tintChannel(channel).toString(16).padStart(2, "0");
    return `#${toHex(red)}${toHex(green)}${toHex(blue)}`;
  };
  const shadeColor = (color: string, shade: number): string => {
    const red = parseInt(color.slice(1, 3), 16);
    const green = parseInt(color.slice(3, 5), 16);
    const blue = parseInt(color.slice(5, 7), 16);
    const shadeChannel = (channel: number) => Math.round(channel * (1 - shade));
    const toHex = (channel: number) => shadeChannel(channel).toString(16).padStart(2, "0");
    return `#${toHex(red)}${toHex(green)}${toHex(blue)}`;
  };

  targets.forEach((target) => {
    target.style.setProperty(key, themeColor);
    target.style.setProperty(key + "-light", `${themeColor}14`);
    target.style.setProperty("--el-color-primary", themeColor);
    for (let i = 1; i <= 9; i++) {
      target.style.setProperty(`--el-color-primary-light-${i}`, tintColor(themeColor, i / 10));
    }
    target.style.setProperty("--el-color-primary-dark-2", shadeColor(themeColor, 0.2));
  });
};

/**
 * 生成主题色
 * @param theme
 * @returns
 */
export const getThemeCluster = (theme: string): string[] => {
  const tintColor = (color: string, tint: number) => {
    let red: any = parseInt(color.slice(0, 2), 16);
    let green: any = parseInt(color.slice(2, 4), 16);
    let blue: any = parseInt(color.slice(4, 6), 16);

    if (tint === 0) {
      // when primary color is in its rgb space
      return [red, green, blue].join(",");
    } else {
      red += Math.round(tint * (255 - red));
      green += Math.round(tint * (255 - green));
      blue += Math.round(tint * (255 - blue));

      red = red.toString(16);
      green = green.toString(16);
      blue = blue.toString(16);

      return `#${red}${green}${blue}`;
    }
  };

  const shadeColor = (color: string, shade: number): string => {
    let red: any = parseInt(color.slice(0, 2), 16);
    let green: any = parseInt(color.slice(2, 4), 16);
    let blue: any = parseInt(color.slice(4, 6), 16);

    red = Math.round((1 - shade) * red);
    green = Math.round((1 - shade) * green);
    blue = Math.round((1 - shade) * blue);

    red = red.toString(16);
    green = green.toString(16);
    blue = blue.toString(16);

    return `#${red}${green}${blue}`;
  };

  const clusters = [theme];
  for (let i = 0; i <= 9; i++) {
    clusters.push(tintColor(theme, Number((i / 10).toFixed(2))));
  }
  clusters.push(shadeColor(theme, 0.1));
  return clusters;
};

/**
 * 获取主题css
 * @param url
 * @param callback
 * @param variable
 */
export const getCSSString = (callback: IFunction, variable?: string): void => {
  if (variable) {
    (window as any)[variable] = chalkCss;
  }
  callback(chalkCss);
};

/**
 * 应用全局明暗模式
 * @param mode
 */
export const applyColorMode = (mode: string): void => {
  const root = document.documentElement;
  const body = document.body;
  if (!root || !body) {
    return;
  }

  const colorMode = mode === "dark" ? "dark" : "light";
  const tokens = themeModeTokens[colorMode];

  root.classList.toggle("dark", colorMode === "dark");
  body.classList.remove("hh-color-mode-light", "hh-color-mode-dark");
  body.classList.add(`hh-color-mode-${colorMode}`);

  Object.keys(tokens).forEach((key) => {
    body.style.setProperty(key, tokens[key]);
  });
};

/**
 * 设置全局明暗模式
 * @param mode
 */
export const setColorMode = (mode: string): void => {
  const colorMode = mode === "dark" ? "dark" : "light";
  setThemeConfigToCache(EThemeSetting.ColorMode, colorMode);
  applyColorMode(colorMode);
  emits.emit(EMitt.OnSetTheme, [EThemeSetting.ColorMode, `${EThemeSetting.ColorMode}-${colorMode}`]);
  emits.emit(EMitt.OnSetColorMode, colorMode);
};

export const updateStyle = (style: string, oldCluster: string[], newCluster: string[]): string => {
  let newStyle = style;
  oldCluster.forEach((color, index) => {
    newStyle = newStyle.replace(new RegExp(color, "ig"), newCluster[index]);
  });
  return newStyle;
};

/**
 * 更新主题色
 * @param themeColor
 * @param val
 * @returns
 */
export const updateTheme = (val: string): void => {
  emits.emit(EMitt.OnLoading, true);
  const head = document.getElementsByTagName("head")[0];
  const themeCluster = getThemeCluster(val.replace("#", ""));
  const getHandler = (variable: string, id: string) => {
    return () => {
      const originalCluster = getThemeCluster("#409eff".replace("#", ""));
      const newStyle = updateStyle((window as any)[variable], originalCluster, themeCluster);
      let styleTag = document.getElementById(id);
      if (!styleTag) {
        styleTag = document.createElement("style");
        styleTag.setAttribute("id", id);
        head.appendChild(styleTag);
      }
      styleTag.innerText = newStyle;
      emits.emit(EMitt.OnLoading, false);
    };
  };
  const chalkHandler = getHandler("__chalk", "chalk-style");
  if (!(window as any)["__chalk"]) {
    getCSSString(chalkHandler, "__chalk");
  } else {
    chalkHandler();
  }
};
