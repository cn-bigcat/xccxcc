<template>
  <div class="hh-login" :style="loginBackgroundStyle">
    <div class="hh-login-wrap">
      <div class="hh-login-left hidden-sm-and-down">
        <p class="hh-login-left-title">禾禾管理系统</p>
      </div>

      <div class="hh-login-right">
        <div class="hh-login-right-main">
          <h4 class="hh-login-right-main-title">登录</h4>
          <el-form ref="formRef" label-width="80px" :status-icon="true" :model="login" :rules="rules" @keyup.enter="onLogin">
            <el-form-item label-width="0" prop="username">
              <el-input v-model="login.username" placeholder="用户名" prefix-icon="user" autocomplete="off"></el-input>
            </el-form-item>
            <el-form-item label-width="0" prop="password">
              <el-input placeholder="密码" v-model="login.password" prefix-icon="lock" autocomplete="off" show-password></el-input>
            </el-form-item>
            <el-form-item label-width="0" prop="captcha">
              <el-space class="hh-login-right-main-code">
                <el-input v-model="login.captcha" placeholder="验证码" prefix-icon="first-aid-kit"></el-input>
                <img style="vertical-align: middle; height: 40px; cursor: pointer" :src="state.captchaUrl" @click="onRefreshCode" alt="" />
              </el-space>
            </el-form-item>
            <el-form-item label-width="0">
              <el-button type="primary" size="small" :disabled="state.loading" @click="onLogin" class="hh-login-right-main-btn"> 登录 </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    <div class="login-footer">
      <p><a href="https://www.hehe.io/" target="_blank">禾禾管理系统</a>{{ state.year }} © hehe.io</p>
    </div>
  </div>
</template>

<script lang="ts" setup>
import app from "@/constants/app";
import { CacheToken } from "@/constants/cacheKey";
import baseService from "@/service/baseService";
import { useAppStore } from "@/store";
import { setCache } from "@/utils/cache";
import { getUuid } from "@/utils/utils";
import { ElMessage } from "element-plus";
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";

const store = useAppStore();
const router = useRouter();

// 替换为本地静态资源或线上图片地址即可启用登录页图片背景
const loginBackgroundImage = "";

const state = reactive({
  captchaUrl: "",
  loading: false,
  year: new Date().getFullYear()
});

const login = reactive({ username: "", password: "", captcha: "", uuid: "" });

const loginBackgroundStyle = computed(() => ({
  "--hh-login-bg-image": loginBackgroundImage ? `url("${loginBackgroundImage}")` : "none"
}));

onMounted(() => {
  //清理数据
  store.logout();
  getCaptchaUrl();
});
const formRef = ref();

const rules = ref({
  username: [{ required: true, message: "必填项不能为空", trigger: "blur" }],
  password: [{ required: true, message: "必填项不能为空", trigger: "blur" }],
  captcha: [{ required: true, message: "必填项不能为空", trigger: "blur" }]
});

const getCaptchaUrl = () => {
  login.uuid = getUuid();
  state.captchaUrl = `${app.api}/captcha?uuid=${login.uuid}`;
};

const onRefreshCode = () => {
  getCaptchaUrl();
};

const onLogin = () => {
  formRef.value.validate((valid: boolean) => {
    if (valid) {
      state.loading = true;
      baseService
        .post("/login", login)
        .then((res) => {
          state.loading = false;
          if (res.code === 0) {
            setCache(CacheToken, res.data, true);
            ElMessage.success("登录成功");
            router.push("/");
          } else {
            ElMessage.error(res.msg);
          }
        })
        .catch(() => {
          state.loading = false;
          onRefreshCode();
        });
    }
  });
};
</script>

<style lang="less" scoped>
@import url("@/assets/theme/base.less");
.hh-login {
  width: 100vw;
  height: 100vh;
  background-color: #e9eef5;
  background-image:
    linear-gradient(135deg, rgba(255, 255, 255, 0.08) 0%, rgba(255, 255, 255, 0.02) 100%),
    var(--hh-login-bg-image),
    linear-gradient(135deg, #3906ef 0%, #e9eef5 52%, #0063ed 100%);
  background-position: center center;
  background-repeat: no-repeat;
  background-size: cover;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  @media only screen and (max-width: 992px) {
    .hh-login-wrap {
      width: 96% !important;
    }
    .hh-login-right {
      width: 100% !important;
    }
  }

  &-wrap {
    margin: 0 auto;
    width: 1000px;
    box-shadow: -4px 5px 10px var(--hh-shadow-color);
    animation-duration: 1s;
    animation-fill-mode: both;
    border-radius: 5px;
    overflow: hidden;
  }

  &-left {
    justify-content: center;
    flex-direction: column;
    background-color: @--color-primary;
    color: #fff;
    float: left;
    width: 50%;

    &-title {
      text-align: center;
      color: #fff;
      font-weight: 300;
      letter-spacing: 2px;
      font-size: 32px;
    }
  }

  &-right {
    border-left: none;
    color: var(--hh-text-primary);
    background-color: var(--hh-bg-container);
    width: 50%;
    float: left;

    &-main {
      margin: 0 auto;
      width: 65%;
      &-title {
        color: var(--hh-text-emphasis);
        margin-bottom: 40px;
        font-weight: 500;
        font-size: 24px;
        text-align: center;
        letter-spacing: 4px;
      }

      &-lang .iconfont {
        font-size: 20px;
        color: var(--hh-text-secondary);
        font-weight: 800;
        width: 20px;
        height: 20px;
      }

      :deep(.el-form-item) {
        margin-bottom: 22px;
      }

      :deep(.el-input__wrapper) {
        background-color: transparent;
        box-shadow: none;
        border-radius: 0;
        border-bottom: 1px solid var(--hh-border-color);
        padding-left: 0;
        padding-right: 0;

        .el-input__inner {
          color: var(--hh-text-primary);
        }

        .el-input__prefix,
        .el-input__suffix {
          color: var(--hh-text-secondary);
        }
      }

      :deep(.el-input__wrapper.is-focus) {
        border-bottom-color: @--color-primary;
      }

      :deep(.el-input__inner::placeholder) {
        color: var(--hh-text-secondary);
      }

      :deep(.el-form-item__error) {
        padding-top: 4px;
      }

      &-code {
        width: 100%;
        .el-space__item:first-child {
          flex: 1;
        }
      }
      &-btn {
        width: 100%;
        height: 45px;
        font-size: 18px !important;
        letter-spacing: 2px;
        font-weight: 300 !important;
        cursor: pointer;
        margin-top: 30px;
        font-family: neo, sans-serif;
        transition: 0.25s;
      }
    }
  }

  .login-footer {
    text-align: center;
    position: absolute;
    bottom: 0;
    padding: 20px;
    color: rgba(255, 255, 255, 0.72);
    p {
      margin: 10px 0;
    }
    a {
      padding: 0 5px;
      color: rgba(255, 255, 255, 0.72);
      &:focus,
      &:hover {
        color: #fff;
      }
    }
  }

  &-left,
  &-right {
    position: relative;
    min-height: 500px;
    align-items: center;
    display: flex;
  }

  @keyframes animate-down {
    0%,
    60%,
    75%,
    90%,
    to {
      animation-timing-function: cubic-bezier(0.215, 0.61, 0.355, 1);
    }
    0% {
      opacity: 0;
      transform: translate3d(0, -3000px, 0);
    }
    60% {
      opacity: 1;
      transform: translate3d(0, 25px, 0);
    }
    75% {
      transform: translate3d(0, -10px, 0);
    }
    90% {
      transform: translate3d(0, 5px, 0);
    }
    to {
      transform: none;
    }
  }

  .animate-down {
    animation-name: animate-down;
  }
}

:global(html.dark) {
  .hh-login {
    background-color: #18202b;
    background-image:
      linear-gradient(135deg, rgba(15, 23, 34, 0.56) 0%, rgba(24, 32, 43, 0.72) 100%),
      var(--hh-login-bg-image),
      linear-gradient(135deg, #0f1722 0%, #18202b 52%, #222c38 100%);

    &-wrap {
      box-shadow: -6px 10px 24px rgba(0, 0, 0, 0.45);
    }

    &-left {
      background: linear-gradient(160deg, color-mix(in srgb, @--color-primary 88%, #ffffff) 0%, @--color-primary 100%);
    }

    &-right {
      background-color: var(--hh-bg-container);
    }
  }
}
</style>
