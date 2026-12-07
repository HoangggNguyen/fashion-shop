import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authStore, errorMessage, http, type AuthSession } from '@fashion/core';

interface Envelope<T> { data: T; success: boolean; error: { message: string } | null }

export default function AuthPage({ register = false }: { register?: boolean }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const endpoint = register ? '/auth/register' : '/auth/login';
      const body = register ? { email, password, fullName } : { email, password };
      const response = await http.post<Envelope<AuthSession>>(endpoint, body);
      authStore.set(response.data.data);
      navigate('/account');
    } catch (submitError) {
      setError(errorMessage(submitError));
    } finally {
      setBusy(false);
    }
  }

  return <main className="auth-page"><div className="auth-art"><div className="auth-art-text"><span>ÉLAN / SÀI GÒN</span><p>Less, but<br /><em>better.</em></p></div></div>
    <div className="auth-panel"><p className="eyebrow">CHÀO MỪNG ĐẾN VỚI ÉLAN</p><h1>{register ? 'Tạo tài khoản.' : 'Rất vui gặp lại.'}</h1><p className="auth-lede">{register ? 'Bắt đầu hành trình xây dựng tủ đồ có chủ đích.' : 'Đăng nhập để tiếp tục hành trình của bạn.'}</p>
      <form onSubmit={submit} className="form-stack">{register && <label>Họ và tên<input required value={fullName} onChange={(event) => setFullName(event.target.value)} autoComplete="name" /></label>}
        <label>Email<input required type="email" value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="email" /></label>
        <label>Mật khẩu<input required minLength={8} type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete={register ? 'new-password' : 'current-password'} /></label>
        {!register && <div className="forgot-link"><Link to="/forgot-password">Quên mật khẩu?</Link></div>}
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button button-dark full-button" disabled={busy}>{busy ? 'ĐANG XỬ LÝ…' : register ? 'TẠO TÀI KHOẢN' : 'ĐĂNG NHẬP'} <span>↗</span></button>
      </form>
      <p className="auth-switch">{register ? 'Đã có tài khoản?' : 'Bạn mới đến Élan?'} <Link to={register ? '/login' : '/register'}>{register ? 'Đăng nhập' : 'Tạo tài khoản'}</Link></p>
    </div></main>;
}
