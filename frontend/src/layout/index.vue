<template>
  <div class="apple-layout">
    <header class="top-nav" :class="{ 'top-nav--scrolled': isScrolled }">
      <div class="top-nav__inner">
        <router-link class="brand" :to="homePath">
          <img :src="setting.logo" alt="平台标识" class="brand__logo" />
          <span class="brand__name">{{ setting.title }}</span>
        </router-link>

        <el-menu
          class="desktop-menu"
          mode="horizontal"
          :default-active="activeMenuPath"
          :ellipsis="false"
          @select="onSelect"
        >
          <template v-for="entry in navEntries" :key="entry.key">
            <el-menu-item v-if="entry.type === 'item'" :index="entry.path">
              {{ entry.title }}
            </el-menu-item>
            <el-sub-menu v-else :index="entry.key">
              <template #title>{{ entry.title }}</template>
              <el-menu-item
                v-for="child in entry.children"
                :key="child.path"
                :index="child.path"
              >
                {{ child.title }}
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>

        <div class="top-nav__actions">
          <el-button
            class="mobile-trigger"
            text
            @click="mobileDrawer = true"
            aria-label="打开菜单"
          >
            <el-icon><Menu /></el-icon>
          </el-button>

          <el-dropdown trigger="click">
            <div class="user-chip">
              <el-avatar
                :src="userStore.avatar || undefined"
                :size="30"
                class="user-chip__avatar"
              />
              <span class="user-chip__name">{{ userStore.userName || "用户" }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goRoleHome">
                  返回首页
                </el-dropdown-item>
                <el-dropdown-item @click="goAccount">
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <el-drawer
      v-model="mobileDrawer"
      title="菜单"
      direction="ltr"
      size="280px"
      class="mobile-drawer"
    >
      <el-menu
        class="mobile-menu"
        :default-active="activeMenuPath"
        @select="onSelectMobile"
      >
        <template v-for="entry in navEntries" :key="entry.key">
          <el-menu-item v-if="entry.type === 'item'" :index="entry.path">
            {{ entry.title }}
          </el-menu-item>
          <el-sub-menu v-else :index="entry.key">
            <template #title>{{ entry.title }}</template>
            <el-menu-item
              v-for="child in entry.children"
              :key="child.path"
              :index="child.path"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
      <div class="mobile-drawer__actions">
        <el-button class="mobile-btn" @click="goAccount">个人中心</el-button>
        <el-button class="mobile-btn" type="danger" plain @click="handleLogout">
          退出登录
        </el-button>
      </div>
    </el-drawer>

    <main class="layout-main">
      <router-view v-slot="{ Component }">
        <transition name="page-fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ArrowDown, Menu } from "@element-plus/icons-vue";
import { computed, onMounted, onUnmounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import setting from "@/setting";
import useUserStore from "@/store/modules/user";

interface NavItem {
  type: "item";
  key: string;
  title: string;
  path: string;
}

interface NavGroup {
  type: "group";
  key: string;
  title: string;
  children: NavItem[];
}

type NavEntry = NavItem | NavGroup;

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();

const mobileDrawer = ref(false);
const isScrolled = ref(false);

const homePath = computed(() => {
  return userStore.userRole === "admin" ? "/admin/user-management" : "/user/home";
});

const normalizePath = (path: string) => {
  if (!path) return "/";
  return path.startsWith("/") ? path : `/${path}`;
};

const joinPath = (parentPath: string, childPath: string) => {
  const child = normalizePath(childPath);
  if (childPath.startsWith("/")) return child;
  const parent = normalizePath(parentPath).replace(/\/$/, "");
  return `${parent}${child === "/" ? "" : child}`;
};

const dedupeItems = (items: NavItem[]) => {
  const map = new Map<string, NavItem>();
  items.forEach((item) => {
    if (!map.has(item.path)) {
      map.set(item.path, item);
    }
  });
  return Array.from(map.values());
};

const buildEntries = (routes: any[], parentPath = ""): NavEntry[] => {
  const entries: NavEntry[] = [];

  routes.forEach((record) => {
    const fullPath = joinPath(parentPath, record.path || "/");
    const title = String(record.meta?.title || record.name || fullPath);
    const hidden = record.meta?.hidden === true;
    const children = Array.isArray(record.children) ? record.children : [];

    if (children.length > 0) {
      const childEntries = buildEntries(children, fullPath);
      const childItems = dedupeItems(
        childEntries.flatMap((entry) =>
          entry.type === "item" ? [entry] : entry.children
        )
      );

      if (hidden) {
        entries.push(...childItems);
        return;
      }

      if (childItems.length > 1) {
        entries.push({
          type: "group",
          key: `group:${fullPath}`,
          title,
          children: childItems
        });
        return;
      }

      if (childItems.length === 1) {
        entries.push(childItems[0]);
        return;
      }
    }

    if (!hidden) {
      entries.push({
        type: "item",
        key: `item:${fullPath}`,
        title,
        path: fullPath
      });
    }
  });

  return entries;
};

const flattenToItems = (entries: NavEntry[]) => {
  return dedupeItems(
    entries.flatMap((entry) =>
      entry.type === "item" ? [entry] : entry.children
    )
  );
};

const navEntries = computed<NavEntry[]>(() => {
  const built = buildEntries(userStore.menuRoutes as any[]);
  const allItems = flattenToItems(built);

  if (userStore.userRole === "admin") {
    const userItems = allItems.filter((item) => item.path.startsWith("/user/"));
    const adminItems = allItems.filter((item) => item.path.startsWith("/admin/"));
    const otherItems = allItems.filter(
      (item) =>
        !item.path.startsWith("/user/") && !item.path.startsWith("/admin/")
    );

    const entries: NavEntry[] = [...otherItems, ...userItems];

    if (adminItems.length > 0) {
      entries.push({
        type: "group",
        key: "group:admin-management",
        title: "管理",
        children: adminItems
      });
    }

    return entries;
  }

  return allItems;
});

const allMenuPaths = computed(() =>
  navEntries.value.flatMap((entry) =>
    entry.type === "item" ? [entry.path] : entry.children.map((item) => item.path)
  )
);

const matchPath = (currentPath: string, targetPath: string) =>
  currentPath === targetPath || currentPath.startsWith(`${targetPath}/`);

const activeMenuPath = computed(() => {
  const matched = allMenuPaths.value
    .filter((path) => matchPath(route.path, path))
    .sort((a, b) => b.length - a.length);
  return matched[0] || "";
});

const onSelect = (path: string) => {
  if (path) {
    router.push(path);
  }
};

const onSelectMobile = (path: string) => {
  onSelect(path);
  mobileDrawer.value = false;
};

const goAccount = () => {
  router.push("/user/account");
  mobileDrawer.value = false;
};

const goRoleHome = () => {
  router.push(homePath.value);
  mobileDrawer.value = false;
};

const handleLogout = async () => {
  await userStore.userLogout();
  window.location.href = "/login";
};

const onScroll = () => {
  isScrolled.value = window.scrollY > 8;
};

onMounted(() => {
  window.addEventListener("scroll", onScroll, { passive: true });
});

onUnmounted(() => {
  window.removeEventListener("scroll", onScroll);
});
</script>

<style scoped lang="scss">
.apple-layout {
  min-height: 100vh;
  background: var(--apple-bg);
}

.top-nav {
  position: sticky;
  top: 0;
  z-index: 60;
  backdrop-filter: saturate(180%) blur(24px);
  background: rgba(250, 250, 252, 0.78);
  border-bottom: 1px solid transparent;
  transition: border-color 0.28s ease, box-shadow 0.28s ease;

  &--scrolled {
    border-bottom-color: rgba(210, 210, 215, 0.9);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  }
}

.top-nav__inner {
  height: var(--apple-nav-height);
  max-width: var(--apple-content-max);
  margin: 0 auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  column-gap: 24px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.brand__logo {
  width: 30px;
  height: 30px;
  border-radius: 8px;
}

.brand__name {
  font-size: 16px;
  font-weight: 600;
  color: var(--apple-text);
  white-space: nowrap;
}

:deep(.desktop-menu.el-menu--horizontal) {
  border-bottom: none;
  background: transparent;
  min-width: 0;

  .el-menu-item,
  .el-sub-menu__title {
    height: var(--apple-nav-height);
    border-bottom: 2px solid transparent;
    color: var(--apple-text-secondary);
    font-weight: 500;
    transition: color 0.2s ease;
  }

  .el-menu-item:hover,
  .el-sub-menu__title:hover,
  .el-menu-item.is-active {
    color: var(--apple-text);
  }

  .el-menu-item.is-active {
    border-bottom-color: var(--apple-accent);
  }
}

.top-nav__actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--apple-border);
  background: #fff;
  cursor: pointer;
  max-width: 220px;
}

.user-chip__avatar {
  flex-shrink: 0;
}

.user-chip__name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--apple-text);
  font-size: 13px;
}

.mobile-trigger {
  display: none;
  font-size: 20px;
  color: var(--apple-text);
}

.layout-main {
  min-height: calc(100vh - var(--apple-nav-height));
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.24s ease, transform 0.24s ease;
}

.page-fade-enter-from,
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

.mobile-drawer__actions {
  margin-top: 20px;
  display: grid;
  gap: 10px;
}

.mobile-btn {
  width: 100%;
}

@media (max-width: 1080px) {
  :deep(.desktop-menu.el-menu--horizontal) {
    display: none;
  }

  .mobile-trigger {
    display: inline-flex;
  }
}

@media (max-width: 760px) {
  .top-nav__inner {
    grid-template-columns: minmax(0, 1fr) auto;
  }

  .brand__name {
    font-size: 14px;
  }

  .user-chip {
    display: none;
  }
}
</style>
