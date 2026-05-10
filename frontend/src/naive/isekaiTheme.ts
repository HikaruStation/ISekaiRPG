import type { GlobalThemeOverrides } from 'naive-ui'

/**
 * 与 agent.md §5.5 对齐：深色底、工会蓝主色、木色辅边（卡片边框等）
 */
export const isekaiThemeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: '#7c9cff',
    primaryColorHover: '#93adff',
    primaryColorPressed: '#6388e8',
    primaryColorSuppl: '#7c9cff',
    borderRadius: '12px',
    borderRadiusSmall: '8px',
    bodyColor: '#12151c',
    cardColor: '#1a1f2e',
    modalColor: '#1a1f2e',
    popoverColor: '#1a1f2e',
    tableColor: '#1a1f2e',
    tableHeaderColor: '#222838',
    textColor1: '#f0f2f7',
    textColor2: '#c8cdd8',
    textColor3: '#8b93a7',
    borderColor: '#2a3040',
    dividerColor: '#2a3040',
    hoverColor: '#252b3d',
    pressedColor: '#2a3145',
    inputColor: '#1e2433',
    placeholderColor: '#6b7288',
  },
  Layout: {
    color: '#12151c',
    headerColor: '#161a22',
    headerBorderColor: '#2a3040',
    siderColor: '#1a1f2e',
    footerColor: '#161a22',
  },
  Card: {
    color: '#1a1f2e',
    borderColor: 'rgba(196, 165, 116, 0.28)',
    titleTextColor: '#f0f2f7',
    borderRadius: '12px',
  },
  Button: {
    borderRadiusMedium: '12px',
  },
  Input: {
    color: '#1e2433',
    borderColor: '#2a3040',
    borderHover: 'rgba(196, 165, 116, 0.4)',
    borderFocus: '#7c9cff',
    boxShadowFocus: '0 0 0 2px rgba(124, 156, 255, 0.25)',
  },
  Tag: {
    borderRadius: '8px',
  },
}
