import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import TopNavbar from './TopNavbar';
import { useWebSocket } from '@/hooks/useWebSocket';

const AppLayout = () => {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const { prices, connected } = useWebSocket();

  return (
    <div className="app-shell min-h-screen">
      {/* Background Orbs */}
      <div className="bg-orb bg-orb-1" />
      <div className="bg-orb bg-orb-2" />

      {mobileNavOpen && (
        <button
          type="button"
          aria-label="Dismiss navigation overlay"
          className="fixed inset-0 z-30 bg-black/60 backdrop-blur-sm md:hidden"
          onClick={() => setMobileNavOpen(false)}
        />
      )}

      {/* Sidebar */}
      <Sidebar
        collapsed={sidebarCollapsed}
        mobileOpen={mobileNavOpen}
        onNavigate={() => setMobileNavOpen(false)}
        onToggle={() => setSidebarCollapsed(!sidebarCollapsed)}
      />

      {/* Main Content */}
      <div
        className="app-main min-h-screen flex flex-col"
        style={{ '--sidebar-offset': `${sidebarCollapsed ? 76 : 248}px` }}
      >
        <TopNavbar connected={connected} onMenuClick={() => setMobileNavOpen(true)} />

        <main className="flex-1 px-4 py-6 md:px-7 md:py-7 xl:px-9 xl:py-8 relative z-10">
          <div className="content-container">
            <Outlet context={{ prices, connected }} />
          </div>
        </main>
      </div>
    </div>
  );
};

export default AppLayout;
