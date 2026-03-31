import React from 'react';
import './Navbar.css';

const Navbar = ({ activeTab, setActiveTab }) => {
  const tabs = [
    "Home", "Analytics", "Alerts", "Certificates", "Donors", "Requests", "Camps"
  ];

  return (
    <nav className="navbar glass-panel">
      <div className="navbar-container container">
        <div className="navbar-brand">
          <span className="brand-icon">🩸</span>
          <h1>BloodBank</h1>
        </div>
        
        <ul className="navbar-links">
          {tabs.map((tab) => (
            <li key={tab}>
              <button 
                className={`nav-link ${activeTab === tab ? 'active' : ''}`}
                onClick={() => setActiveTab(tab)}
              >
                {tab}
              </button>
            </li>
          ))}
        </ul>
        
        <div className="navbar-actions">
          <button className="user-profile">
            <div className="avatar">JD</div>
            <span className="user-name">John Doe</span>
            <span className="dropdown-icon">▼</span>
          </button>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
