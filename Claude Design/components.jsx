// components.jsx — Shared UI primitives

const { useState } = React;

// ─── Color tokens ─────────────────────────────────────────────────────────────
const C = {
  bg1: '#12161C', bg2: '#192332',
  t1: '#FFFFFF', t2: '#B0BEC5', t3: '#78909C',
  orange: '#FF682D', amber: '#FFA000', teal: '#1CB4C6',
  lime: '#B2D34A', purple: '#513D69', red: '#FF232F',
  border: 'rgba(255,255,255,0.08)',
  border2: 'rgba(255,255,255,0.14)',
};

const STATUS_META = {
  'Neu':            { color: '#78909C' },
  'In Schätzung':   { color: '#FFA000' },
  'Geschätzt':      { color: '#1CB4C6' },
  'Abgeschlossen':  { color: '#B2D34A' },
  'Offen':          { color: '#78909C' },
  'In Bearbeitung': { color: '#FFA000' },
};

// ─── Badge ────────────────────────────────────────────────────────────────────
function Badge({ status, small }) {
  const color = (STATUS_META[status] || { color: C.t3 }).color;
  return (
    <span style={{
      display: 'inline-flex', alignItems: 'center', gap: 5,
      padding: small ? '2px 8px' : '4px 10px', borderRadius: 20,
      fontSize: small ? 11 : 12, fontWeight: 600,
      color, background: color + '1a', border: `1px solid ${color}40`,
      whiteSpace: 'nowrap',
    }}>
      <span style={{ width: small?5:6, height: small?5:6, borderRadius:'50%', background: color, flexShrink:0 }}/>
      {status}
    </span>
  );
}

// ─── Button ───────────────────────────────────────────────────────────────────
function Btn({ children, onClick, variant='primary', size='md', disabled, full, style:sx }) {
  const [hov, setHov] = useState(false);
  const variants = {
    primary:   { background: C.orange,           color:'#fff', border:'none' },
    secondary: { background: C.purple+'44',       color:'#fff', border:`1px solid ${C.purple}80` },
    ghost:     { background: hov?C.border:'transparent', color:C.t2, border:`1px solid ${C.border}` },
    danger:    { background: C.red+'18',          color:C.red, border:`1px solid ${C.red}40` },
    teal:      { background: C.teal+'18',         color:C.teal, border:`1px solid ${C.teal}50` },
    lime:      { background: C.lime+'18',         color:C.lime, border:`1px solid ${C.lime}50` },
    amber:     { background: C.amber+'18',        color:C.amber, border:`1px solid ${C.amber}50` },
  };
  const pads = { sm:'5px 12px', md:'8px 16px', lg:'11px 22px' };
  const fss  = { sm:12, md:13, lg:14 };
  const v = variants[variant] || variants.primary;
  return (
    <button onClick={onClick} disabled={disabled}
      onMouseEnter={()=>setHov(true)} onMouseLeave={()=>setHov(false)}
      style={{
        ...v, padding:pads[size], borderRadius:8,
        fontFamily:'DM Sans', fontWeight:600, fontSize:fss[size],
        cursor: disabled?'not-allowed':'pointer',
        opacity: disabled?0.4 : hov?0.85:1,
        transition:'opacity 0.12s', whiteSpace:'nowrap',
        width: full?'100%':undefined, ...sx,
      }}>{children}</button>
  );
}

// ─── Text input ───────────────────────────────────────────────────────────────
function Inp({ value, onChange, placeholder, type='text', style:sx, onKeyDown, autoFocus }) {
  const [focus, setFocus] = useState(false);
  return (
    <input type={type} value={value}
      onChange={e=>onChange(e.target.value)} onKeyDown={onKeyDown}
      onFocus={()=>setFocus(true)} onBlur={()=>setFocus(false)}
      placeholder={placeholder} autoFocus={autoFocus}
      style={{
        width:'100%', padding:'9px 12px', background:C.bg1, borderRadius:8,
        fontFamily:'DM Sans', fontSize:14, color:C.t1, outline:'none',
        border:`1px solid ${focus?C.orange+'80':C.border}`,
        transition:'border-color 0.15s', ...sx,
      }}/>
  );
}

// ─── Textarea ─────────────────────────────────────────────────────────────────
function Txa({ value, onChange, placeholder, rows=3, style:sx }) {
  const [focus, setFocus] = useState(false);
  return (
    <textarea value={value} onChange={e=>onChange(e.target.value)}
      onFocus={()=>setFocus(true)} onBlur={()=>setFocus(false)}
      placeholder={placeholder} rows={rows}
      style={{
        width:'100%', padding:'9px 12px', background:C.bg1, borderRadius:8,
        fontFamily:'DM Sans', fontSize:13, color:C.t1, resize:'vertical', outline:'none',
        border:`1px solid ${focus?C.orange+'80':C.border}`,
        transition:'border-color 0.15s', ...sx,
      }}/>
  );
}

// ─── Form field wrapper ───────────────────────────────────────────────────────
function Field({ label, children, required, hint }) {
  return (
    <div style={{ display:'flex', flexDirection:'column', gap:6 }}>
      <label style={{ fontSize:11, fontWeight:700, color:C.t3, textTransform:'uppercase', letterSpacing:'0.07em' }}>
        {label}{required && <span style={{color:C.orange}}> *</span>}
      </label>
      {children}
      {hint && <span style={{fontSize:11,color:C.t3}}>{hint}</span>}
    </div>
  );
}

// ─── Modal ────────────────────────────────────────────────────────────────────
function Modal({ title, children, onClose, width=480 }) {
  return (
    <div style={{
      position:'fixed', inset:0, background:'rgba(0,0,0,0.65)',
      display:'flex', alignItems:'center', justifyContent:'center',
      zIndex:200, padding:24,
    }} onClick={onClose}>
      <div style={{
        background:C.bg2, borderRadius:12, border:`1px solid ${C.border2}`,
        width:'100%', maxWidth:width, padding:'26px 28px',
        boxShadow:'0 32px 80px rgba(0,0,0,0.6)',
      }} onClick={e=>e.stopPropagation()}>
        <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:22 }}>
          <h3 style={{ fontSize:16, fontWeight:700, color:C.t1 }}>{title}</h3>
          <button onClick={onClose} style={{ background:'none', border:'none', color:C.t3, cursor:'pointer', fontSize:18, padding:'2px 6px' }}>✕</button>
        </div>
        {children}
      </div>
    </div>
  );
}

// ─── Confirm dialog ───────────────────────────────────────────────────────────
function Confirm({ message, onConfirm, onCancel, danger }) {
  return (
    <Modal title="Bestätigung" onClose={onCancel} width={380}>
      <p style={{ fontSize:14, color:C.t2, lineHeight:1.55, marginBottom:22 }}>{message}</p>
      <div style={{ display:'flex', justifyContent:'flex-end', gap:10 }}>
        <Btn variant="ghost" onClick={onCancel}>Abbrechen</Btn>
        <Btn variant={danger?'danger':'primary'} onClick={onConfirm}>Bestätigen</Btn>
      </div>
    </Modal>
  );
}

// ─── Top navigation bar ───────────────────────────────────────────────────────
function Topbar({ onNav, user, breadcrumbs=[] }) {
  return (
    <div style={{
      height:54, background:C.bg2, borderBottom:`1px solid ${C.border}`,
      display:'flex', alignItems:'center', padding:'0 28px', gap:8,
      position:'sticky', top:0, zIndex:100,
    }}>
      <div style={{ display:'flex', alignItems:'center', gap:8, cursor:'pointer', marginRight:6 }}
        onClick={()=>onNav('dashboard')}>
        <div style={{
          width:28, height:28, borderRadius:7, background:C.orange,
          display:'flex', alignItems:'center', justifyContent:'center',
          fontSize:14, fontWeight:800, color:'#fff',
        }}>S</div>
        <span style={{ fontWeight:700, fontSize:14, color:C.t1, letterSpacing:'-0.01em' }}>Schätztool</span>
      </div>
      {breadcrumbs.map((bc, i) => (
        <React.Fragment key={i}>
          <span style={{ color:C.t3, fontSize:13 }}>/</span>
          <span onClick={bc.nav} style={{
            fontSize:13, fontWeight: i===breadcrumbs.length-1?600:400,
            color: bc.nav ? C.teal : C.t2,
            cursor: bc.nav?'pointer':'default',
          }}>{bc.label}</span>
        </React.Fragment>
      ))}
      <div style={{ flex:1 }}/>
      {user && (
        <div style={{ display:'flex', alignItems:'center', gap:10 }}>
          <span style={{ fontSize:13, color:C.t2 }}>{user.name}</span>
          <div style={{
            width:30, height:30, borderRadius:'50%', background:C.purple,
            display:'flex', alignItems:'center', justifyContent:'center',
            fontSize:12, fontWeight:700, color:'#fff',
          }}>{user.name.charAt(0)}</div>
          <Btn variant="ghost" size="sm" onClick={()=>onNav('login')}>Abmelden</Btn>
        </div>
      )}
    </div>
  );
}

// ─── Card ─────────────────────────────────────────────────────────────────────
function Card({ children, onClick, style:sx }) {
  const [hov, setHov] = useState(false);
  return (
    <div onClick={onClick}
      onMouseEnter={()=>setHov(true)} onMouseLeave={()=>setHov(false)}
      style={{
        background:C.bg2, borderRadius:10,
        border:`1px solid ${hov&&onClick?C.border2:C.border}`,
        cursor:onClick?'pointer':'default',
        transition:'all 0.15s',
        transform: hov&&onClick?'translateY(-1px)':'none',
        ...sx,
      }}>{children}</div>
  );
}

// ─── Number input (PT) ────────────────────────────────────────────────────────
function NumInp({ value, onChange, placeholder='—', style:sx }) {
  const [focus, setFocus] = useState(false);
  return (
    <input type="number" value={value===''?'':value} min={0} step={0.5}
      onChange={e=>onChange(e.target.value===''?'':Number(e.target.value))}
      placeholder={placeholder}
      onFocus={()=>setFocus(true)} onBlur={()=>setFocus(false)}
      style={{
        width:72, padding:'7px 10px', textAlign:'center',
        background:C.bg1, borderRadius:8,
        fontFamily:'DM Mono', fontSize:13, color:C.t1, outline:'none',
        border:`1px solid ${focus?C.orange+'80':C.border}`,
        transition:'border-color 0.15s', ...sx,
      }}/>
  );
}

// ─── Tabs ─────────────────────────────────────────────────────────────────────
function Tabs({ tabs, active, onChange }) {
  return (
    <div style={{ display:'flex', gap:2, borderBottom:`1px solid ${C.border}` }}>
      {tabs.map(t => (
        <button key={t.id} onClick={()=>onChange(t.id)} style={{
          background:'none', border:'none', cursor:'pointer',
          padding:'12px 18px', fontSize:13, fontWeight:600,
          color: active===t.id ? C.t1 : C.t3,
          borderBottom: active===t.id ? `2px solid ${C.orange}` : '2px solid transparent',
          marginBottom:-1, transition:'color 0.15s',
          fontFamily:'DM Sans',
        }}>{t.label}</button>
      ))}
    </div>
  );
}

// ─── Section label ────────────────────────────────────────────────────────────
function SLabel({ children }) {
  return (
    <div style={{ fontSize:11, fontWeight:700, color:C.t3, textTransform:'uppercase', letterSpacing:'0.08em', marginBottom:12 }}>
      {children}
    </div>
  );
}

// ─── Empty state ──────────────────────────────────────────────────────────────
function Empty({ icon='○', title, sub, action }) {
  return (
    <div style={{ textAlign:'center', padding:'52px 24px' }}>
      <div style={{ fontSize:32, marginBottom:14, opacity:0.3 }}>{icon}</div>
      <div style={{ fontSize:15, fontWeight:600, color:C.t2, marginBottom:6 }}>{title}</div>
      {sub && <div style={{ fontSize:13, color:C.t3, marginBottom:18 }}>{sub}</div>}
      {action}
    </div>
  );
}

// ─── Toast / Banner ───────────────────────────────────────────────────────────
function Banner({ type='info', children }) {
  const colors = { info:C.teal, warn:C.amber, success:C.lime, error:C.red };
  const color = colors[type] || C.teal;
  return (
    <div style={{
      padding:'10px 14px', borderRadius:8, fontSize:13, color,
      background: color+'18', border:`1px solid ${color}40`,
      display:'flex', alignItems:'flex-start', gap:8,
    }}>
      <span style={{ flexShrink:0, fontWeight:700 }}>{type==='warn'?'⚠':type==='error'?'✕':type==='success'?'✓':'ℹ'}</span>
      <span>{children}</span>
    </div>
  );
}

// ─── Progress bar ─────────────────────────────────────────────────────────────
function ProgressBar({ value, total, color }) {
  const pct = total>0 ? Math.round(value/total*100) : 0;
  const c = color || (pct===100?C.lime:pct>0?C.amber:C.t3);
  return (
    <div style={{ display:'flex', alignItems:'center', gap:10 }}>
      <div style={{ flex:1, height:5, background:C.border, borderRadius:3, overflow:'hidden' }}>
        <div style={{ height:'100%', width:`${pct}%`, background:c, borderRadius:3, transition:'width 0.3s' }}/>
      </div>
      <span style={{ fontSize:11, color:C.t3, fontFamily:'DM Mono', minWidth:32 }}>{value}/{total}</span>
    </div>
  );
}

// ─── Divider ─────────────────────────────────────────────────────────────────
function HDivider() {
  return <div style={{ height:1, background:C.border }}/>;
}

Object.assign(window, {
  C, STATUS_META,
  Badge, Btn, Inp, Txa, Field, Modal, Confirm, Topbar, Card,
  NumInp, Tabs, SLabel, Empty, Banner, ProgressBar, HDivider,
});
