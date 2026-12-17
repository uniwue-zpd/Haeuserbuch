export default defineAppConfig({
  ui: {
    colors: {
      neutral: 'zinc'
    },
    breadcrumb: {
      variants: {
        active: {
          true: { link: 'font-medium text-dimmed select-none' },
          false: { link: 'font-medium text-primary' }
        }
      },
      compoundVariants: [
        { color: 'primary', active: true, class: { link: 'text-dimmed' } },
        { disabled: false, active: false, to: true, class: { link: 'hover:text-primary' } }
      ]
    }
  }
})
