import { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router-dom'

// 简易鉴权守卫：未来可接入真实 token 校验
const fakeAuthed = true

const AuthGuard = ({ children }: { children: ReactNode }) => {
  const location = useLocation()
  if (!fakeAuthed) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  return <>{children}</>
}

export default AuthGuard

