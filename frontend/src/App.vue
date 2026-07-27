<template>
  <div id="app">
    <NavBar />
    <div class="main-container">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

:root {
  --lf-bg: #fdf6ee;
  --lf-card: #ffffff;
  --lf-card-warm: #fefaf5;
  --lf-panel: #ffffff;
  --lf-panel-solid: #ffffff;
  --lf-border: #e6ddd0;
  --lf-border-light: #f0eae0;
  --lf-border-strong: #d4c8b8;
  --lf-text: #3d3228;
  --lf-text-secondary: #6b5f52;
  --lf-muted: #a89880;
  --lf-accent: #f26b4b;
  --lf-accent-hover: #e85a3a;
  --lf-accent-light: #fef0ec;
  --lf-accent-deep: #d45535;
  --lf-warning: #f4c542;
  --lf-warning-light: #fef9e8;
  --lf-success: #5cb885;
  --lf-danger: #e05555;
  --lf-radius-sm: 6px;
  --lf-radius: 10px;
  --lf-radius-lg: 16px;
  --lf-radius-full: 20px;
  --lf-shadow-card: 0 2px 12px rgba(61, 50, 40, 0.06);
  --lf-shadow-hover: 0 4px 20px rgba(61, 50, 40, 0.10);
  --lf-shadow-button: 0 2px 8px rgba(242, 107, 75, 0.25);
}

body {
  min-width: 320px;
  font-family: system-ui, 'PingFang SC', 'Microsoft YaHei', 'Hiragino Sans GB', sans-serif;
  color: var(--lf-text);
  background: var(--lf-bg);
}

a {
  color: inherit;
}

button,
input,
textarea {
  font-family: inherit;
}

#app {
  min-height: 100dvh;
}

.main-container {
  width: min(960px, calc(100% - 32px));
  margin: 0 auto;
  padding: 24px 16px 48px;
  min-height: calc(100dvh - 64px);
}

/* Cards */
.el-card {
  --el-card-border-color: var(--lf-border);
  --el-card-bg-color: var(--lf-card);
  --el-card-border-radius: var(--lf-radius);
  color: var(--lf-text);
  box-shadow: var(--lf-shadow-card);
}

/* Buttons */
.el-button {
  border-radius: var(--lf-radius-full);
  font-weight: 600;
  transition: all 160ms ease;
}

.el-button--primary {
  --el-button-bg-color: var(--lf-accent);
  --el-button-border-color: var(--lf-accent);
  --el-button-text-color: #ffffff;
  --el-button-hover-bg-color: var(--lf-accent-hover);
  --el-button-hover-border-color: var(--lf-accent-hover);
  --el-button-active-bg-color: var(--lf-accent-deep);
  --el-button-active-border-color: var(--lf-accent-deep);
  box-shadow: var(--lf-shadow-button);
}

.el-button--default {
  --el-button-bg-color: var(--lf-card);
  --el-button-border-color: var(--lf-border);
  --el-button-text-color: var(--lf-text);
  --el-button-hover-bg-color: var(--lf-accent-light);
  --el-button-hover-border-color: var(--lf-accent);
  --el-button-hover-text-color: var(--lf-accent);
}

/* Inputs */
.el-input__wrapper,
.el-textarea__inner,
.el-select__wrapper {
  border-radius: var(--lf-radius-sm);
  background: var(--lf-card);
  box-shadow: 0 0 0 1px var(--lf-border) inset;
}

.el-input__wrapper.is-focus,
.el-textarea__inner:focus,
.el-select__wrapper.is-focused {
  box-shadow: 0 0 0 1px var(--lf-accent) inset, 0 0 0 3px rgba(242, 107, 75, 0.12);
}

.el-input__inner,
.el-textarea__inner {
  color: var(--lf-text);
}

.el-input__inner::placeholder,
.el-textarea__inner::placeholder {
  color: var(--lf-muted);
}

/* Form labels & misc */
.el-form-item__label,
.el-checkbox,
.el-radio,
.el-pagination__total,
.el-pagination__sizes,
.el-pagination button,
.el-pager li {
  color: var(--lf-text-secondary);
}

/* Dropdowns & overlays */
.el-select-dropdown,
.el-picker-panel,
.el-message-box,
.el-dialog {
  background: var(--lf-card);
  border: 1px solid var(--lf-border);
  color: var(--lf-text);
  border-radius: var(--lf-radius-lg);
  box-shadow: var(--lf-shadow-hover);
}

.el-select-dropdown__item:hover,
.el-select-dropdown__item.is-hovering {
  background: var(--lf-accent-light);
}

.el-select-dropdown__item.selected {
  color: var(--lf-accent);
  font-weight: 600;
}

.el-popper.is-light {
  background: var(--lf-card);
  border: 1px solid var(--lf-border);
  color: var(--lf-text);
}

/* Dialog */
.el-dialog__header {
  padding: 20px 24px 0;
}

.el-dialog__body {
  padding: 16px 24px;
}

.el-dialog__footer {
  padding: 0 24px 20px;
}

/* Empty state */
.el-empty__description p {
  color: var(--lf-muted);
}

/* Message box */
.el-message-box__title {
  color: var(--lf-text);
}

.el-message-box__message {
  color: var(--lf-text-secondary);
}

/* Pagination active */
.el-pager li.is-active {
  background: var(--lf-accent);
  color: #ffffff;
  border-radius: var(--lf-radius-sm);
}

.el-pager li:hover {
  color: var(--lf-accent);
}

/* Date picker */
.el-date-table td.current:not(.disabled) .el-date-table-cell__text {
  background: var(--lf-accent);
  border-radius: var(--lf-radius-sm);
}

.el-date-table td.today .el-date-table-cell__text {
  color: var(--lf-accent);
}

/* Tabs override for search quick-tabs */
.el-radio-group .el-radio-button__inner {
  border-color: var(--lf-border);
  background: var(--lf-card);
  color: var(--lf-text-secondary);
}

.el-radio-group .el-radio-button__original-radio:checked + .el-radio-button__inner {
  background: var(--lf-accent);
  border-color: var(--lf-accent);
  color: #ffffff;
  box-shadow: none;
}

@media (max-width: 768px) {
  .main-container {
    width: min(100% - 16px, 960px);
    padding-top: 16px;
  }

  .el-button {
    border-radius: var(--lf-radius);
  }
}
</style>
