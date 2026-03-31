import React from 'react';
import './DashboardView.css';

const DashboardView = () => {
  return (
    <div className="dashboard-view slide-in">
      <div className="hero-section glass-panel">
        <h1 className="hero-title">Central Blood Bank Portal</h1>
        <p className="hero-subtitle">
          Manage donors, process urgent blood requests, and monitor stock levels in real time.
        </p>
        <div className="hero-actions">
          <button className="btn btn-primary">Add New Donor</button>
          <button className="btn btn-outline">View Active Requests</button>
        </div>
      </div>

      <div className="stats-grid">
        <div className="stat-card glass-panel">
          <h3>Total Donors</h3>
          <div className="stat-value text-primary">1,248</div>
          <div className="stat-trend positive">↑ 12% this month</div>
        </div>
        <div className="stat-card glass-panel">
          <h3>Available Units</h3>
          <div className="stat-value text-secondary">340 L</div>
          <div className="stat-trend">Stable</div>
        </div>
        <div className="stat-card glass-panel urgent-pulse">
          <h3>Critical Requests</h3>
          <div className="stat-value text-danger">4 Active</div>
          <div className="stat-trend negative">Requires immediate action</div>
        </div>
      </div>

      <div className="recent-activity glass-panel">
        <div className="section-header">
          <h2>Recent Donor Registrations</h2>
          <button className="btn btn-sm btn-outline">View All</button>
        </div>
        <table className="modern-table">
          <thead>
            <tr>
              <th>Donor ID</th>
              <th>Name</th>
              <th>Blood Group</th>
              <th>Last Donated</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>#D-8492</td>
              <td>Sarah Jenkins</td>
              <td><span className="badge badge-group o-pos">O+</span></td>
              <td>Oct 24, 2024</td>
              <td><span className="badge badge-success">Eligible</span></td>
            </tr>
            <tr>
              <td>#D-8491</td>
              <td>Michael Chen</td>
              <td><span className="badge badge-group a-neg">A-</span></td>
              <td>Nov 02, 2024</td>
              <td><span className="badge badge-warning">Deferred</span></td>
            </tr>
            <tr>
              <td>#D-8490</td>
              <td>Elena Rodriguez</td>
              <td><span className="badge badge-group b-pos">B+</span></td>
              <td>Today</td>
              <td><span className="badge badge-success">Eligible</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default DashboardView;
