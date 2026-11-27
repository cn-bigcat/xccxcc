<script lang="ts">
import "@/assets/css/app.less";
import "@/assets/theme/index.less";
import "@/assets/theme/mobile.less";
import FullscreenLayout from "@/layout/fullscreen-layout.vue";
import Layout from "@/layout/index.vue";
import { ElConfigProvider } from "element-plus";
import { defineComponent, onMounted, reactive, watch } from "vue";
import { useRoute } from "vue-router";
import { useAppStore } from "@/store";
import app from "./constants/app";
import { EPageLayoutEnum, EThemeColor, EThemeSetting } from "./constants/enum";
import { IObject } from "./types/interface";
import { applyColorMode, getThemeConfigCache, setThemeColor, updateTheme } from "./utils/theme";

export default defineComponent({
  name: "App",
  components: { Layout, FullscreenLayout, [ElConfigProvider.name as string]: ElConfigProvider },
  setup() {
    const store = useAppStore();
    const route = useRoute();
    const state = reactive({
      layout: location.href.includes("pop=true") ? EPageLayoutEnum.fullscreen : EPageLayoutEnum.page
    });
    onMounted(() => {
      const themeCache = getThemeConfigCache();
      const colorMode = String(themeCache[EThemeSetting.ColorMode] || "light");
      applyColorMode(colorMode);
      const themeColor = themeCache[EThemeSetting.ThemeColor];
      setThemeColor(EThemeColor.ThemeColor, themeColor);
      updateTheme(themeColor);
    });
    watch(
      () => [route.path, route.query, route.fullPath] as const,
      ([path, query, fullPath]) => {
        store.$patch({ activeTabName: fullPath });
        state.layout = app.fullscreenPages.includes(path) || (query as IObject)["pop"] ? EPageLayoutEnum.fullscreen : EPageLayoutEnum.page;
      }
    );
    return {
      store,
      state,
      pageTag: EPageLayoutEnum.page
    };
  }
});
</script>
<template>
  <el-config-provider>
    <div
      v-if="!store.appIsRender"
      v-loading="true"
      :element-loading-fullscreen="true"
      :element-loading-lock="true"
      style="width: 100vw; height: 100vh; position: absolute; top: 0; left: 0; z-index: 99999; background: var(--hh-mask-bg, #fff)"
    ></div>
    <template v-if="store.appIsReady">
      <layout v-if="state.layout === pageTag"> </layout>
      <fullscreen-layout v-else></fullscreen-layout>
    </template>
  </el-config-provider>
</template>
