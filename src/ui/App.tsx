import './App.css'
import PageRouter from './router/PageRouter'
import MainLayout from './layouts/MainLayout'
// import LoginPage from './pages/Auth/LoginPage'
// import RegisterPage from './pages/Auth/RegisterPage'
// import { getCurrentUser, logout } from './utils/auth'
// import React, { useState } from 'react'

function App() {
  // const [user, setUser] = useState(getCurrentUser());
  // const [showRegister, setShowRegister] = useState(false);

  // if (!user) {
  //   return (
  //     <div className='app'>
  //       {showRegister ? (
  //         <RegisterPage onRegister={() => setShowRegister(false)} />
  //       ) : (
  //         <LoginPage onLogin={() => setUser(getCurrentUser())} />
  //       )}
  //       <div style={{textAlign:'center',marginTop:12}}>
  //         {showRegister ? (
  //           <span style={{color:'#1976d2',cursor:'pointer'}} onClick={()=>setShowRegister(false)}>已有账号？去登录</span>
  //         ) : (
  //           <span style={{color:'#1976d2',cursor:'pointer'}} onClick={()=>setShowRegister(true)}>没有账号？去注册</span>
  //         )}
  //       </div>
  //     </div>
  //   )
  // }

  return (
    <div className='app'>
      <div style={{position:'absolute',top:10,right:20}}>
        <span style={{color:'#1976d2',cursor:'pointer'}} onClick={()=>{logout();setUser(null)}}>退出登录</span>
      </div>
      <MainLayout>
        <PageRouter />
      </MainLayout>
    </div>
  )
}

export default App