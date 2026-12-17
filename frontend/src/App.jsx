import { useEffect, useState } from 'react';
import { api, clearCredentials, loadCredentials } from './api/client.js';
import AuthPage from './pages/AuthPage.jsx';
import StudentHome from './pages/StudentHome.jsx';
import AdminHome from './pages/AdminHome.jsx';

export default function App() {
  const [user, setUser] = useState(() => {
    try {
      return loadCredentials() ? JSON.parse(sessionStorage.getItem('user')) : null;
    } catch {
      return null;
    }
  });

  useEffect(() => {
    if (user) sessionStorage.setItem('user', JSON.stringify(user));
  }, [user]);

  function logout() {
    clearCredentials();
    sessionStorage.removeItem('user');
    setUser(null);
  }

  if (!user) return <AuthPage onLogin={setUser} />;

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <span className="logo">🏫</span>
          <div>
            <h1>Smart Campus Complaints</h1>
            <small>LNCT Group of Colleges</small>
          </div>
        </div>
        <div className="userbox">
          <span>
            {user.name} <span className={`pill role-${user.role}`}>{user.role}</span>
          </span>
          <button className="btn ghost" onClick={logout}>Logout</button>
        </div>
      </header>
      <main>{user.role === 'ADMIN' ? <AdminHome /> : <StudentHome user={user} />}</main>
    </div>
  );
}
