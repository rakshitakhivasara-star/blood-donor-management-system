import React, { useState } from 'react';
import Navbar from './Navbar';
import DashboardView from './DashboardView';

function App() {
  const [activeTab, setActiveTab] = useState('Home');

  return (
    <div className="app-container">
      <Navbar activeTab={activeTab} setActiveTab={setActiveTab} />
      
      <main className="container" style={{ paddingBottom: '100px' }}>
        {activeTab === 'Home' && <DashboardView />}
        {activeTab !== 'Home' && (
          <div className="glass-panel" style={{ padding: '60px', textAlign: 'center', marginTop: '40px' }}>
            <h2 style={{ fontSize: '2rem', color: 'var(--primary)' }}>{activeTab} Module</h2>
            <p style={{ color: 'var(--text-light)', marginTop: '20px', fontSize: '1.2rem' }}>
              This component is currently a placeholder for the migrated {activeTab} Java Swing module.
              <br/><br/>
              To complete the migration, Spring Boot REST controllers must be mapped to your MySQL database to serve this frontend React component.
            </p>
          </div>
        )}
      </main>
    </div>
  );
}

export default App;
