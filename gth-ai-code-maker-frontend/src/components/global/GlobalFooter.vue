<template>
  <a-layout-footer class="footer">
    <div class="footer-content">
      <p class="copyright">
        <a href="http://gth8.site" target="_blank" rel="noopener noreferrer" class="author-link">
          网站作者 - gth
        </a>
      </p>
    </div>
  </a-layout-footer>
</template>

<script setup lang="ts">
// 无需额外的响应式数据
</script>

<style scoped>
.footer {
  --gf-sky: #7dd3fc;
  --gf-mint: #6ee7b7;
  --gf-teal: #2a8f9c;
  --gf-teal-soft: #4a9fad;
  --gf-text: #2a7a87;
  --gf-text-muted: #5a9aa6;
  --gf-border: rgba(125, 211, 252, 0.4);

  text-align: center;
  padding: 18px 28px !important;
  margin-top: 0;
  line-height: normal;
  background: linear-gradient(0deg,
      rgba(240, 249, 255, 0.92) 0%,
      rgba(255, 255, 255, 0.9) 100%) !important;
  backdrop-filter: blur(16px) saturate(1.2);
  border-top: 1px solid rgba(186, 230, 253, 0.65);
  box-shadow: 0 -4px 24px rgba(56, 189, 248, 0.06);
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
}

.copyright {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.02em;
  color: var(--gf-text-muted);
  line-height: 1.5;
}

.author-link {
  color: var(--gf-teal-soft);
  text-decoration: none;
  transition:
    color 0.2s ease,
    text-shadow 0.2s ease;
}

.author-link:hover {
  color: var(--gf-teal);
  text-shadow: 0 0 20px rgba(56, 189, 248, 0.25);
}

.author-link:active {
  color: #0d9488;
}
</style>
