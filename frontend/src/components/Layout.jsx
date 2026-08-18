import { useState } from 'react'
import Sidebar from './Sidebar'
import Topbar from './Topbar'

const SIDEBAR_OPEN = 240
const SIDEBAR_CLOSED = 68

export default function Layout({ children }) {
  const [collapsed, setCollapsed] = useState(false)
  const [mobileOpen, setMobileOpen] = useState(false)

  // Détecter mobile
  const [isMobile, setIsMobile] = useState(() => window.innerWidth < 768)
  useState(() => {
    const handler = () => setIsMobile(window.innerWidth < 768)
    window.addEventListener('resize', handler)
    return () => window.removeEventListener('resize', handler)
  })

  const sidebarW = isMobile ? 0 : (collapsed ? SIDEBAR_CLOSED : SIDEBAR_OPEN)

  return (
    <div style={styles.shell}>
      {/* Overlay mobile */}
      {isMobile && mobileOpen && (
        <div
          style={styles.overlay}
          onClick={() => setMobileOpen(false)}
        />
      )}

      <Sidebar
        collapsed={collapsed}
        onToggle={() => setCollapsed(c => !c)}
        isMobile={isMobile}
        mobileOpen={mobileOpen}
        onMobileClose={() => setMobileOpen(false)}
      />

      <div style={{ ...styles.content, marginLeft: sidebarW }}>
        <Topbar
          collapsed={collapsed}
          onToggle={() => isMobile ? setMobileOpen(o => !o) : setCollapsed(c => !c)}
          isMobile={isMobile}
        />
        <main style={styles.main}>
          {children}
        </main>
      </div>
    </div>
  )
}

const styles = {
  shell: { display: 'flex', minHeight: '100vh', background: '#f0f4f8' },
  overlay: {
    position: 'fixed', inset: 0,
    background: 'rgba(0,0,0,0.45)',
    zIndex: 99,
  },
  content: {
    flex: 1, display: 'flex', flexDirection: 'column',
    minHeight: '100vh', transition: 'margin-left 0.25s ease',
  },
  main: { padding: '0 16px 28px', flex: 1 },
}
