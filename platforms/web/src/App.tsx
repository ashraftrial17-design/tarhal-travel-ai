import {useEffect,useState} from "react";
import {navigationItems,type NavigationId} from "./navigation";

function App(){
  const [active,setActive]=useState<NavigationId>("home");
  useEffect(()=>{
    document.documentElement.lang="ar";
    document.documentElement.dir="rtl";
  },[]);
  const activeLabel=navigationItems.find(item=>item.id===active)?.label??"الرئيسية";
  return <div className="app-shell">
    <aside className="sidebar" aria-label="القائمة الرئيسية">
      <div className="brand-lockup">
        <img className="brand-logo" src="/brand/tarhal-logo-original.webp" alt="شعار ترحال للسفريات والسياحة"/>
        <span className="platform-caption">منصة إدارة السفر والسياحة</span>
      </div>
      <nav className="primary-nav">
        {navigationItems.map(item=><button className={`nav-item ${active===item.id?"is-active":""}`} key={item.id} type="button" aria-current={active===item.id?"page":undefined} onClick={()=>setActive(item.id)}>
          <span>{item.label}</span>{active===item.id&&<span className="active-marker" aria-hidden="true"/>}
        </button>)}
      </nav>
      <div className="sidebar-footer"><span className="connection-dot"/><span>واجهة محلية تجريبية</span></div>
    </aside>
    <main className="main-area">
      <header className="topbar">
        <div><p className="eyebrow">ترحال AI</p><h1>{activeLabel}</h1></div>
        <div className="topbar-meta"><span className="platform-pill">Web</span><span className="platform-pill platform-pill-desktop">Windows Desktop</span></div>
      </header>
      {active==="home"
        ?<section className="welcome-panel" aria-labelledby="welcome-title">
          <div className="welcome-copy"><span className="section-kicker">مرحباً بك</span><h2 id="welcome-title">كل أعمال السفر في مكان واحد</h2><p>هذه هي القاعدة المشتركة لواجهتي الويب وWindows. يجري تجهيز الوحدات وربطها بطبقة بيانات موحدة بعد اعتماد واجهات الخدمات والصلاحيات.</p></div>
          <div className="welcome-mark" aria-hidden="true">ت</div>
        </section>
        :<section className="module-panel" aria-live="polite"><span className="section-kicker">الوحدة المحددة</span><h2>{activeLabel}</h2><p>تم تجهيز نقطة الدخول والتنقل لهذه الوحدة. لن تظهر بيانات وهمية؛ ستُفعّل الوظائف بعد توصيلها بمصادر البيانات والصلاحيات المعتمدة.</p></section>}
      <section className="status-grid" aria-label="حالة تأسيس المنصة">
        <article className="status-card"><span className="card-label">واجهة الويب</span><strong>الأساس قيد البناء</strong><p>تخطيط عربي متجاوب ومكونات مشتركة.</p></article>
        <article className="status-card"><span className="card-label">تطبيق Windows</span><strong>غلاف سطح المكتب</strong><p>يستخدم واجهة الويب نفسها لتوحيد التجربة.</p></article>
        <article className="status-card"><span className="card-label">البيانات</span><strong>غير متصلة بعد</strong><p>لا يتم إنشاء أو عرض بيانات تشغيلية افتراضية.</p></article>
      </section>
      <footer className="main-footer"><span>ترحال AI</span><span>الهوية الرسمية محفوظة دون تعديل</span></footer>
    </main>
  </div>;
}
export default App;