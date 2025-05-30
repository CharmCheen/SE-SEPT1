import React, { useState } from 'react';
import { register } from '../../utils/auth';
import './AuthPage.scss';

const RegisterPage: React.FC<{ onRegister: () => void }> = ({ onRegister }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const result = register(username, password);
    if (result.success) {
      setSuccess('注册成功，请登录');
      setError('');
      setUsername('');
      setPassword('');
      onRegister();
    } else {
      setError(result.error || '注册失败');
      setSuccess('');
    }
  };

  return (
    <div className="auth-page">
      <h2>注册</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="用户名"
          value={username}
          onChange={e => setUsername(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="密码"
          value={password}
          onChange={e => setPassword(e.target.value)}
          required
        />
        <button type="submit">注册</button>
      </form>
      {error && <div className="auth-error">{error}</div>}
      {success && <div className="auth-success">{success}</div>}
    </div>
  );
};

export default RegisterPage;
