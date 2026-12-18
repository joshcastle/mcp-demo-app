<template>
  <footer
    v-if="$nav.currentLayout !== 'cover' && $nav.currentLayout !== 'end'"
    class="pointer-events-none fixed bottom-0 left-0 right-0 z-10"
  >
    <div class="flex items-center justify-between px-10 pb-2.5 text-[11px] text-slate-400/80">
      <div class="flex items-center gap-2 font-medium tracking-wide">
        <span class="inline-block h-1.5 w-1.5 rounded-full bg-amber-400"></span>
        <span>Forge Your Own AI Arsenal</span>
        <span class="text-slate-600">·</span>
        <span class="text-slate-500">Model Context Protocol Workshop</span>
      </div>
      <div class="font-mono text-slate-400/90">
        {{ $nav.currentPage }} <span class="text-slate-600">/</span> {{ $nav.total }}
      </div>
    </div>
    <div class="h-[2px] w-full bg-slate-800/80">
      <div
        class="h-full bg-gradient-to-r from-amber-500 via-orange-400 to-sky-400 transition-all duration-300"
        :style="{ width: `${($nav.currentPage / $nav.total) * 100}%` }"
      />
    </div>
  </footer>
</template>
