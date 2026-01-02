import { BrowserRouter as Router, Routes, Route, Outlet } from 'react-router-dom';
import './styles/Admin.css';

// Pages
import AdminLayout from './components/AdminLayout';
import AdminTicketPage from './pages/pass/AdminTicketPage';
import AdminProductPage from './pages/product/AdminProductPage';
import AdminReservationPage from './pages/reservation/AdminReservationPage';
import AdminMarketPostPage from './pages/trade/AdminMarketPostPage';
import AdminTradePage from './pages/trade/AdminTradePage';

// 임시 제외: 불러올 때 404 발생하는 페이지들은 라우트에서 제거

// 아직 없는 파일은 import 에러가 날 수 있으니 주석 처리하거나 빈 파일 생성 필요
// import AdminDashboardPage from './pages/AdminDashboardPage'; 
// import AdminMemberPage from './pages/AdminMemberPage';
// import AdminCenterPage from './pages/AdminCenterPage';

function App() {
  /*
  useEffect(() => {
    // Load Bootstrap JS
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/js/bootstrap.bundle.min.js';
    script.async = true;
    document.body.appendChild(script);

    return () => {
      document.body.removeChild(script);
    };
  }, []);
  */

  return (
    <Router
      future={{
        v7_startTransition: true,
        v7_relativeSplatPath: true,
      }}
    >
      <Routes>
        {/* 1. 로그인 페이지 (레이아웃 없음) */}
        <Route path="/" element={<AdminLayout />} />

        {/* 2. 관리자 레이아웃 적용 그룹 */}
        {/* AdminLayout을 공통 부모로 사용합니다. */}
        <Route element={<LayoutWrapper />}>

          {/* 이미 만드신 페이지들 */}
          <Route path="/reservations" element={<AdminReservationPage />} />
          <Route path="/trades" element={<AdminTradePage />} />
          <Route path="/tickets" element={<AdminTicketPage />} />
          <Route path="/products" element={<AdminProductPage />} />
          <Route path="/marketposts" element={<AdminMarketPostPage />} />
          <Route path="/trades" element={<AdminTradePage />} />


          {/* FAQ / 커뮤니티 / 공지 / 사용자 페이지는 임시 비활성화 */}

        </Route>
      </Routes>
    </Router>
  );
}

// [Tip] LayoutWrapper: AdminLayout 안에 <Outlet />을 넣어 자식 라우트를 렌더링하게 해줍니다.
function LayoutWrapper() {
  return (
    <AdminLayout>
      <Outlet />
    </AdminLayout>
  );
}

export default App;

