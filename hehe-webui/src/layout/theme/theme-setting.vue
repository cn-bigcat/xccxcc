<script lang="ts">
import { themeSetting } from "@/constants/config";
import { EMitt, ESidebarLayoutEnum, EThemeColor, EThemeSetting } from "@/constants/enum";
import { IObject } from "@/types/interface";
import emits from "@/utils/emits";
import { getThemeConfigCache, setColorMode, setThemeColor, setThemeConfigToCache, updateTheme } from "@/utils/theme";
import { defineComponent, reactive, watch } from "vue";
import "@/assets/css/setting.less";

const themeColorPresets = ["#17B3A3", "#409EFF", "#3E8FFF", "#6366F1", "#722ED1", "#EB2F96", "#FA8C16", "#F5222D"];

const colorModeOptions = [
  { label: "浅色模式", value: "light" },
  { label: "暗色模式", value: "dark" }
];

const sidebarOptions = [
  { label: "暗色侧边栏", value: "dark" },
  { label: "亮色侧边栏", value: "light" }
];

const topHeaderOptions = [
  { label: "亮色顶栏", value: "light" },
  { label: "暗色顶栏", value: "dark" },
  { label: "主题色顶栏", value: "primary" }
];

const navLayoutOptions = [
  { label: "左侧导航", value: ESidebarLayoutEnum.Left },
  { label: "顶部导航", value: ESidebarLayoutEnum.Top },
  { label: "混合导航", value: ESidebarLayoutEnum.Mix }
];

const tabStyleOptions = [
  { label: "默认风格", value: "default" },
  { label: "圆点风格", value: "dot" },
  { label: "卡片风格", value: "card" }
];

const switchOptions = [
  { label: "内容铺满", key: EThemeSetting.ContentFull, description: "关闭后内容区保留居中留白" },
  { label: "Logo 自适应", key: EThemeSetting.LogoAuto, description: "根据布局变化自动调整 Logo 宽度" },
  { label: "多彩图标", key: EThemeSetting.ColorIcon, description: "菜单图标使用彩色风格" },
  { label: "开启标签页", key: EThemeSetting.OpenTabsPage, description: "显示顶部多标签页导航" },
  { label: "菜单排他展开", key: EThemeSetting.SidebarUniOpened, description: "同级菜单一次仅展开一个" }
];

/**
 * 主题设置抽屉
 */
export default defineComponent({
  name: "ThemeSetting",
  props: {
    modelValue: {
      type: Boolean,
      default: false
    }
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const state = reactive({
      themeConfig: getThemeConfigCache() as IObject
    });

    watch(
      () => props.modelValue,
      (visible) => {
        if (visible) {
          state.themeConfig = { ...themeSetting, ...getThemeConfigCache() };
        }
      }
    );

    const closeDrawer = () => {
      emit("update:modelValue", false);
    };

    const updateDrawerVisible = (value: boolean) => {
      emit("update:modelValue", value);
    };

    const updateThemeClassSetting = (key: EThemeSetting, value: string | boolean | number) => {
      state.themeConfig[key] = value;
      setThemeConfigToCache(key, value);
      emits.emit(EMitt.OnSetTheme, [key, `${key}-${value}`]);
    };

    const updateSwitchSetting = (key: EThemeSetting, value: boolean) => {
      state.themeConfig[key] = value;
      setThemeConfigToCache(key, value);
      if (key === EThemeSetting.OpenTabsPage) {
        emits.emit(EMitt.OnSetThemeTabsPage, value);
        return;
      }
      if (key === EThemeSetting.SidebarUniOpened) {
        emits.emit(EMitt.OnSetThemeNotUniqueOpened, value);
        return;
      }
      emits.emit(EMitt.OnSetTheme, [key, `${key}-${value}`]);
    };

    const updateNavLayout = (value: string) => {
      state.themeConfig[EThemeSetting.NavLayout] = value;
      setThemeConfigToCache(EThemeSetting.NavLayout, value);
      emits.emit(EMitt.OnSetTheme, [EThemeSetting.NavLayout, `${EThemeSetting.NavLayout}-${value}`]);
      emits.emit(EMitt.OnSetNavLayout, value);
    };

    const updateTabStyle = (value: string) => {
      updateThemeClassSetting(EThemeSetting.TabStyle, value);
    };

    const updateThemeColorValue = (value?: string | null) => {
      if (!value) {
        return;
      }
      state.themeConfig[EThemeSetting.ThemeColor] = value;
      setThemeConfigToCache(EThemeSetting.ThemeColor, value);
      setThemeColor(EThemeColor.ThemeColor, value);
      updateTheme(value);
    };

    const updateColorModeValue = (value: string) => {
      state.themeConfig[EThemeSetting.ColorMode] = value;
      setColorMode(value);
    };

    return {
      props,
      state,
      closeDrawer,
      updateDrawerVisible,
      sidebarOptions,
      topHeaderOptions,
      navLayoutOptions,
      tabStyleOptions,
      switchOptions,
      colorModeOptions,
      themeColorPresets,
      updateThemeClassSetting,
      updateSwitchSetting,
      updateNavLayout,
      updateTabStyle,
      updateColorModeValue,
      updateThemeColorValue,
      EThemeSetting
    };
  }
});
</script>

<template>
  <el-drawer
    :model-value="props.modelValue"
    title="主题设置"
    size="320px"
    :append-to-body="true"
    direction="rtl"
    class="hh-setting-wrap"
    @close="closeDrawer"
    @update:model-value="updateDrawerVisible"
  >
    <div class="hh-setting">
      <div class="hh-setting-section">
        <div class="hh-setting-title">全局模式</div>
        <el-radio-group class="hh-setting-radio" :model-value="String(state.themeConfig.colorMode)" @change="updateColorModeValue">
          <el-radio-button v-for="item in colorModeOptions" :key="item.value" :label="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">主题色</div>
        <div class="hh-theme">
          <span
            v-for="color in themeColorPresets"
            :key="color"
            class="color"
            :class="{ active: state.themeConfig.themeColor === color }"
            :style="{ backgroundColor: color }"
            @click="updateThemeColorValue(color)"
          ></span>
          <el-color-picker
            class="hh-setting-color-picker"
            :model-value="String(state.themeConfig.themeColor)"
            @change="updateThemeColorValue"
          />
        </div>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">导航模式</div>
        <el-radio-group class="hh-setting-radio" :model-value="String(state.themeConfig.navLayout)" @change="updateNavLayout">
          <el-radio-button v-for="item in navLayoutOptions" :key="item.value" :label="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">侧边栏风格</div>
        <div class="hh-theme">
          <div
            v-for="item in sidebarOptions"
            :key="item.value"
            class="card side"
            :class="[item.value, { active: state.themeConfig.sidebar === item.value }]"
            :title="item.label"
            @click="updateThemeClassSetting(EThemeSetting.Sidebar, item.value)"
          ></div>
        </div>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">顶栏风格</div>
        <div class="hh-theme">
          <div
            v-for="item in topHeaderOptions"
            :key="item.value"
            class="card header"
            :class="[item.value, { active: state.themeConfig.topHeader === item.value }]"
            :title="item.label"
            @click="updateThemeClassSetting(EThemeSetting.TopHeader, item.value)"
          ></div>
        </div>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">标签页风格</div>
        <el-radio-group class="hh-setting-radio" :model-value="String(state.themeConfig.tabStyle)" @change="updateTabStyle">
          <el-radio-button v-for="item in tabStyleOptions" :key="item.value" :label="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <el-divider />

      <div class="hh-setting-section">
        <div class="hh-setting-title">界面开关</div>
        <div class="hh-other">
          <div v-for="item in switchOptions" :key="item.key" class="hh-setting-row">
            <div class="hh-setting-row-left">
              <div class="hh-setting-row-label">{{ item.label }}</div>
              <div class="hh-setting-row-desc">{{ item.description }}</div>
            </div>
            <el-switch :model-value="Boolean(state.themeConfig[item.key])" @change="(value: boolean) => updateSwitchSetting(item.key, value)" />
          </div>
        </div>
      </div>
    </div>
  </el-drawer>
</template>
