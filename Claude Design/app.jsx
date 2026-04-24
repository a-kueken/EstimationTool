// Schätztool.jsx — All screens + App router

const { useState, useMemo } = React;

// ─── Mock data ────────────────────────────────────────────────────────────────

const USER = { name: 'Anna Müller', email: 'anna.mueller@example.com', role: 'Projektmanager' };

const INIT_PROJECTS = [
  { id:1, name:'ERP-Modernisierung', kunde:'Müller AG', description:'Migration des Legacy-ERP-Systems auf moderne Cloud-Infrastruktur. Ablösung SAP R/3 durch S/4HANA mit Datenmigration.', createdAt:'2026-02-01' },
  { id:2, name:'Kundenportal Relaunch', kunde:'Weber GmbH', description:'Neugestaltung des B2B-Kundenportals mit moderner UX, Self-Service-Funktionen und CRM-Integration.', createdAt:'2026-03-15' },
  { id:3, name:'Data Warehouse Setup', kunde:'Becker Industries', description:'Aufbau einer zentralen Datenhaltung und Reporting-Infrastruktur auf Basis von Snowflake und Tableau.', createdAt:'2026-04-10' },
];

const INIT_ESTIMATIONS = [
  { id:1, projectId:1, name:'Phase 1 – Analyse & Konzept', status:'Abgeschlossen', createdAt:'2026-02-10' },
  { id:2, projectId:1, name:'Phase 2 – Implementierung',   status:'In Schätzung',  createdAt:'2026-04-01' },
  { id:3, projectId:1, name:'Phase 3 – Rollout',           status:'Geschätzt',     createdAt:'2026-04-20' },
  { id:4, projectId:2, name:'MVP-Schätzung',               status:'Neu',           createdAt:'2026-04-10' },
];

const INIT_GROUPS = [
  { id:1, estimationId:2, name:'Frontend',              desc:'UI-Komponenten, Screens und UX-Flows' },
  { id:2, estimationId:2, name:'Backend',               desc:'REST-API-Entwicklung und Datenbankschicht' },
  { id:3, estimationId:2, name:'DevOps & Infrastruktur',desc:'CI/CD, Deployment, Cloud-Setup, Monitoring' },
  { id:4, estimationId:3, name:'Rollout-Vorbereitung',  desc:'Technische Vorbereitung der Produktivsysteme' },
  { id:5, estimationId:3, name:'Schulungen',            desc:'Key-User- und Endanwender-Schulungen' },
  { id:6, estimationId:4, name:'Anforderungsanalyse',   desc:'' },
];

const INIT_REQS = [
  { id:1,  groupId:1, name:'Login & Authentifizierung',  desc:'OAuth 2.0, SSO-Integration, Session-Management' },
  { id:2,  groupId:1, name:'Dashboard-Komponente',       desc:'Übersichtsseite mit KPI-Kacheln und Schnellnavigation' },
  { id:3,  groupId:1, name:'Reporting-Modul',            desc:'Charts, Pivot-Tabellen, Export (Excel/PDF)' },
  { id:4,  groupId:2, name:'REST-API Grundstruktur',     desc:'Endpoint-Design, Auth-Middleware, Swagger-Doku' },
  { id:5,  groupId:2, name:'Datenbankmodell',            desc:'Schema-Design, Migrationen, Index-Strategie' },
  { id:6,  groupId:3, name:'CI/CD-Pipeline',             desc:'GitHub Actions, Docker, automatisierte Tests' },
  { id:7,  groupId:4, name:'Technische Dokumentation',   desc:'System- und Betriebshandbuch' },
  { id:8,  groupId:5, name:'Key-User-Schulungen',        desc:'Schulung an 3 Standorten, je 2 Tage' },
  { id:9,  groupId:6, name:'Ist-Analyse Geschäftsprozesse', desc:'' },
  { id:10, groupId:6, name:'Anforderungs-Workshop',      desc:'' },
];

const INIT_ESTIMATORS = [
  { id:1, estimationId:2, email:'max.schmidt@example.com', status:'Abgeschlossen', done:6, total:6 },
  { id:2, estimationId:2, email:'lisa.weber@example.com',  status:'In Bearbeitung', done:4, total:6 },
  { id:3, estimationId:2, email:'tom.becker@example.com',  status:'Offen',          done:0, total:6 },
  { id:4, estimationId:3, email:'hans.maier@example.com',  status:'Abgeschlossen', done:2, total:2 },
  { id:5, estimationId:3, email:'petra.klein@example.com', status:'Abgeschlossen', done:2, total:2 },
  { id:6, estimationId:3, email:'kai.richter@example.com', status:'Abgeschlossen', done:2, total:2 },
];

// estimatorValues[reqId][email] = { pt, comment }
const INIT_EVAL = {
  1: { 'max.schmidt@example.com':{ pt:3,  comment:'Standard OAuth-Flow, gut dokumentiert' },
       'lisa.weber@example.com': { pt:5,  comment:'Aufwändiger wegen SSO-Anforderung' } },
  2: { 'max.schmidt@example.com':{ pt:8,  comment:'' },
       'lisa.weber@example.com': { pt:6,  comment:'Abhängig vom finalen Design-System' } },
  3: { 'max.schmidt@example.com':{ pt:13, comment:'Komplex: viele Chart-Typen, Drill-Down' },
       'lisa.weber@example.com': { pt:10, comment:'' } },
  4: { 'max.schmidt@example.com':{ pt:5,  comment:'' },
       'lisa.weber@example.com': { pt:4,  comment:'' } },
  5: { 'max.schmidt@example.com':{ pt:4,  comment:'PostgreSQL Standard-Setup' },
       'lisa.weber@example.com': { pt:5,  comment:'Komplex wegen Historisierung' } },
  6: { 'max.schmidt@example.com':{ pt:3,  comment:'' },
       'lisa.weber@example.com': { pt:4,  comment:'Kubernetes-Setup aufwändiger als reines Docker' } },
  7: { 'hans.maier@example.com': { pt:5,  comment:'' },
       'petra.klein@example.com':{ pt:6,  comment:'Umfangreicher als erwartet' },
       'kai.richter@example.com':{ pt:4,  comment:'' } },
  8: { 'hans.maier@example.com': { pt:8,  comment:'' },
       'petra.klein@example.com':{ pt:10, comment:'Viele Key-User, 3 Standorte' },
       'kai.richter@example.com':{ pt:9,  comment:'' } },
};

const INIT_FINAL = { 7:5, 8:9 };

// Lisa's partial estimator view
const LISA_DONE = new Set([1,2,3,4]);

// ─── Helpers ──────────────────────────────────────────────────────────────────

let nextId = 100;
const uid = () => ++nextId;
const fmtDate = d => new Date(d).toLocaleDateString('de-DE', { day:'2-digit', month:'2-digit', year:'numeric' });
const avg = vals => vals.length ? Math.round(vals.reduce((a,b)=>a+b,0)/vals.length*10)/10 : 0;
const sum = vals => vals.reduce((a,b)=>a+b,0);

// ─── Login ────────────────────────────────────────────────────────────────────

function LoginScreen({ onNav }) {
  const [email, setEmail] = useState('anna.mueller@example.com');
  const [pw, setPw] = useState('');
  const [loading, setLoading] = useState(false);

  function doLogin() {
    setLoading(true);
    setTimeout(() => { setLoading(false); onNav('dashboard'); }, 600);
  }

  return (
    <div style={{ minHeight:'100vh', display:'flex', flexDirection:'column', alignItems:'center', justifyContent:'center', background:C.bg1, gap:28 }}>
      {/* Branding */}
      <div style={{ textAlign:'center' }}>
        <div style={{ width:52, height:52, borderRadius:14, background:C.orange, display:'flex', alignItems:'center', justifyContent:'center', fontSize:24, fontWeight:800, color:'#fff', margin:'0 auto 14px' }}>S</div>
        <div style={{ fontSize:22, fontWeight:800, color:C.t1, letterSpacing:'-0.02em' }}>Schätztool</div>
        <div style={{ fontSize:13, color:C.t3, marginTop:4 }}>IT-Projekt-Aufwandsschätzungen</div>
      </div>

      {/* Form card */}
      <div style={{ background:C.bg2, borderRadius:14, border:`1px solid ${C.border}`, padding:'32px 36px', width:390, boxShadow:'0 24px 60px rgba(0,0,0,0.4)' }}>
        <h2 style={{ fontSize:17, fontWeight:700, color:C.t1, marginBottom:24 }}>Anmelden</h2>
        <div style={{ display:'flex', flexDirection:'column', gap:16, marginBottom:24 }}>
          <Field label="E-Mail-Adresse" required>
            <Inp value={email} onChange={setEmail} placeholder="name@unternehmen.de" />
          </Field>
          <Field label="Passwort" required>
            <Inp value={pw} onChange={setPw} type="password" placeholder="••••••••"
              onKeyDown={e=>e.key==='Enter'&&doLogin()} />
          </Field>
          <div style={{ display:'flex', justifyContent:'flex-end', marginTop:-8 }}>
            <span style={{ fontSize:12, color:C.teal, cursor:'pointer' }}>Passwort vergessen?</span>
          </div>
        </div>
        <Btn full size="lg" onClick={doLogin} disabled={loading}>
          {loading ? 'Anmelden …' : 'Anmelden'}
        </Btn>
        <HDivider style={{ margin:'20px 0' }}/>
        <div style={{ marginTop:16, textAlign:'center' }}>
          <span style={{ fontSize:12, color:C.t3 }}>Schätzer? </span>
          <span style={{ fontSize:12, color:C.teal, cursor:'pointer' }} onClick={()=>onNav('estimator')}>
            Direkt per Invite-Link →
          </span>
        </div>
      </div>
      <div style={{ fontSize:11, color:C.t3 }}>© 2026 Schätztool · MVP v1.0</div>
    </div>
  );
}

// ─── Dashboard ────────────────────────────────────────────────────────────────

function DashboardScreen({ projects, estimations, onNav, setSelectedProject, addProject }) {
  const [modal, setModal] = useState(false);
  const [form, setForm] = useState({ name:'', kunde:'', description:'' });

  function handleAdd() {
    if (!form.name || !form.kunde) return;
    addProject({ id:uid(), ...form, createdAt:new Date().toISOString().slice(0,10) });
    setForm({ name:'', kunde:'', description:'' });
    setModal(false);
  }

  return (
    <div style={{ minHeight:'100vh', background:C.bg1 }}>
      <Topbar onNav={onNav} user={USER} breadcrumbs={[{ label:'Projekte' }]} />
      <div style={{ maxWidth:1100, margin:'0 auto', padding:'36px 28px' }}>

        {/* Page header */}
        <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:28 }}>
          <div>
            <h1 style={{ fontSize:24, fontWeight:800, color:C.t1, letterSpacing:'-0.02em' }}>Meine Projekte</h1>
            <p style={{ fontSize:13, color:C.t3, marginTop:4 }}>{projects.length} Projekte · {estimations.length} Schätzanforderungen</p>
          </div>
          <Btn onClick={()=>setModal(true)}>+ Neues Projekt</Btn>
        </div>

        {/* Project grid */}
        <div style={{ display:'grid', gridTemplateColumns:'repeat(auto-fill, minmax(320px, 1fr))', gap:16 }}>
          {projects.map(p => {
            const ests = estimations.filter(e=>e.projectId===p.id);
            const inProg = ests.filter(e=>e.status==='In Schätzung').length;
            const done = ests.filter(e=>e.status==='Abgeschlossen').length;
            const est = ests.filter(e=>e.status==='Geschätzt').length;
            return (
              <Card key={p.id}
                onClick={()=>{ setSelectedProject(p.id); onNav('project'); }}
                style={{ padding:22 }}>
                <div style={{ display:'flex', alignItems:'flex-start', justifyContent:'space-between', marginBottom:10 }}>
                  <div>
                    <div style={{ fontSize:15, fontWeight:700, color:C.t1, letterSpacing:'-0.01em', marginBottom:2 }}>{p.name}</div>
                    <div style={{ fontSize:12, color:C.teal, fontWeight:600 }}>{p.kunde}</div>
                  </div>
                  <div style={{ fontSize:10, color:C.t3, fontFamily:'DM Mono', marginTop:2 }}>{fmtDate(p.createdAt)}</div>
                </div>
                <p style={{ fontSize:13, color:C.t3, lineHeight:1.55, marginBottom:16, minHeight:38, textWrap:'pretty' }}>
                  {p.description.length>95 ? p.description.slice(0,95)+'…' : p.description}
                </p>
                <HDivider/>
                <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', paddingTop:12 }}>
                  <span style={{ fontSize:12, color:C.t3 }}>{ests.length} Schätzanforderung{ests.length!==1?'en':''}</span>
                  <div style={{ display:'flex', gap:6 }}>
                    {inProg>0 && <Badge status="In Schätzung" small/>}
                    {est>0    && <Badge status="Geschätzt" small/>}
                    {done>0   && <Badge status="Abgeschlossen" small/>}
                    {ests.length===0 && <span style={{ fontSize:11, color:C.t3 }}>Noch keine</span>}
                  </div>
                </div>
              </Card>
            );
          })}
          {/* Add tile */}
          <div onClick={()=>setModal(true)} style={{
            border:`1.5px dashed ${C.border}`, borderRadius:10, padding:22,
            display:'flex', flexDirection:'column', alignItems:'center', justifyContent:'center',
            gap:8, cursor:'pointer', minHeight:164, color:C.t3,
            transition:'border-color 0.15s',
          }}>
            <span style={{ fontSize:28, lineHeight:1 }}>+</span>
            <span style={{ fontSize:13 }}>Neues Projekt</span>
          </div>
        </div>
      </div>

      {modal && (
        <Modal title="Neues Projekt erstellen" onClose={()=>setModal(false)}>
          <div style={{ display:'flex', flexDirection:'column', gap:14 }}>
            <Field label="Projektname" required>
              <Inp value={form.name} onChange={v=>setForm(f=>({...f,name:v}))} placeholder="z. B. ERP-Modernisierung" autoFocus />
            </Field>
            <Field label="Kunde" required>
              <Inp value={form.kunde} onChange={v=>setForm(f=>({...f,kunde:v}))} placeholder="z. B. Müller AG" />
            </Field>
            <Field label="Beschreibung">
              <Txa value={form.description} onChange={v=>setForm(f=>({...f,description:v}))} placeholder="Kurze Projektbeschreibung …" rows={3}/>
            </Field>
          </div>
          <div style={{ display:'flex', justifyContent:'flex-end', gap:10, marginTop:22 }}>
            <Btn variant="ghost" onClick={()=>setModal(false)}>Abbrechen</Btn>
            <Btn onClick={handleAdd} disabled={!form.name||!form.kunde}>Erstellen</Btn>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── Project Detail ───────────────────────────────────────────────────────────

function ProjectDetailScreen({ projects, estimations, selectedProjectId, onNav, setSelectedEstimation, addEstimation, deleteEstimation }) {
  const project = projects.find(p=>p.id===selectedProjectId);
  const ests = estimations.filter(e=>e.projectId===selectedProjectId);
  const [modal, setModal] = useState(false);
  const [delConfirm, setDelConfirm] = useState(null);
  const [name, setName] = useState('');

  if (!project) return null;

  const statusOrder = { 'In Schätzung':0, 'Geschätzt':1, 'Neu':2, 'Abgeschlossen':3 };
  const sorted = [...ests].sort((a,b)=>(statusOrder[a.status]||9)-(statusOrder[b.status]||9));

  return (
    <div style={{ minHeight:'100vh', background:C.bg1 }}>
      <Topbar onNav={onNav} user={USER} breadcrumbs={[
        { label:'Projekte', nav:()=>onNav('dashboard') },
        { label: project.name },
      ]}/>
      <div style={{ maxWidth:900, margin:'0 auto', padding:'36px 28px' }}>

        {/* Project header card */}
        <Card style={{ padding:'22px 26px', marginBottom:28 }}>
          <div style={{ display:'flex', alignItems:'flex-start', justifyContent:'space-between' }}>
            <div style={{ flex:1 }}>
              <div style={{ fontSize:11, fontWeight:700, color:C.teal, textTransform:'uppercase', letterSpacing:'0.07em', marginBottom:6 }}>{project.kunde}</div>
              <h1 style={{ fontSize:22, fontWeight:800, color:C.t1, letterSpacing:'-0.02em', marginBottom:8 }}>{project.name}</h1>
              <p style={{ fontSize:14, color:C.t2, lineHeight:1.6, maxWidth:600 }}>{project.description}</p>
            </div>
            <Btn variant="ghost" size="sm">✎ Bearbeiten</Btn>
          </div>
          <div style={{ marginTop:16, paddingTop:16, borderTop:`1px solid ${C.border}`, display:'flex', gap:24 }}>
            <div><span style={{ fontSize:11, color:C.t3 }}>Erstellt am </span><span style={{ fontSize:12, color:C.t2, fontFamily:'DM Mono' }}>{fmtDate(project.createdAt)}</span></div>
            <div><span style={{ fontSize:11, color:C.t3 }}>Schätzanforderungen </span><span style={{ fontSize:12, color:C.t2, fontFamily:'DM Mono' }}>{ests.length}</span></div>
          </div>
        </Card>

        {/* Estimations list */}
        <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:16 }}>
          <SLabel>Schätzanforderungen</SLabel>
          <Btn size="sm" onClick={()=>setModal(true)}>+ Neue Schätzanforderung</Btn>
        </div>

        {sorted.length===0
          ? <Empty icon="◻" title="Keine Schätzanforderungen" sub="Erstelle die erste Schätzanforderung für dieses Projekt."
              action={<Btn onClick={()=>setModal(true)}>+ Erstellen</Btn>}/>
          : (
            <Card>
              {sorted.map((est, i) => (
                <div key={est.id}>
                  {i>0 && <HDivider/>}
                  <div style={{ display:'flex', alignItems:'center', gap:14, padding:'16px 20px' }}>
                    <div style={{ flex:1 }}>
                      <div style={{ fontSize:14, fontWeight:600, color:C.t1, marginBottom:3 }}>{est.name}</div>
                      <div style={{ fontSize:12, color:C.t3, fontFamily:'DM Mono' }}>Erstellt {fmtDate(est.createdAt)}</div>
                    </div>
                    <Badge status={est.status}/>
                    <div style={{ display:'flex', gap:8 }}>
                      <Btn size="sm" variant="teal" onClick={()=>{ setSelectedEstimation(est.id); onNav('estimation'); }}>Öffnen</Btn>
                      <Btn size="sm" variant="danger" onClick={()=>setDelConfirm(est.id)}>✕</Btn>
                    </div>
                  </div>
                </div>
              ))}
            </Card>
          )
        }
      </div>

      {modal && (
        <Modal title="Neue Schätzanforderung" onClose={()=>setModal(false)}>
          <Field label="Bezeichnung" required>
            <Inp value={name} onChange={setName} placeholder="z. B. Phase 2 – Implementierung" autoFocus/>
          </Field>
          <div style={{ display:'flex', justifyContent:'flex-end', gap:10, marginTop:22 }}>
            <Btn variant="ghost" onClick={()=>setModal(false)}>Abbrechen</Btn>
            <Btn onClick={()=>{
              addEstimation({ id:uid(), projectId:selectedProjectId, name, status:'Neu', createdAt:new Date().toISOString().slice(0,10) });
              setName(''); setModal(false);
            }} disabled={!name}>Erstellen</Btn>
          </div>
        </Modal>
      )}
      {delConfirm && (
        <Confirm
          message="Diese Schätzanforderung und alle zugehörigen Daten werden unwiderruflich gelöscht."
          danger onCancel={()=>setDelConfirm(null)}
          onConfirm={()=>{ deleteEstimation(delConfirm); setDelConfirm(null); }}/>
      )}
    </div>
  );
}

// ─── Estimation Detail (3 tabs) ───────────────────────────────────────────────

function EstimationDetailScreen({ projects, estimations, groups, reqs, estimators, evalData, onNav, selectedEstimationId, selectedProjectId, setSelectedEstimation, addGroup, addReq, deleteGroup, deleteReq, addEstimator, deleteEstimator, advanceStatus }) {
  const [tab, setTab] = useState('reqs');
  const [expandedGroups, setExpandedGroups] = useState({});
  const [groupModal, setGroupModal] = useState(false);
  const [reqModal, setReqModal] = useState(null); // groupId
  const [estimatorModal, setEstimatorModal] = useState(false);
  const [newGroupForm, setNewGroupForm] = useState({ name:'', desc:'' });
  const [newReqForm, setNewReqForm] = useState({ name:'', desc:'' });
  const [newEmail, setNewEmail] = useState('');
  const [startConfirm, setStartConfirm] = useState(false);
  const [forceConfirm, setForceConfirm] = useState(false);

  const est = estimations.find(e=>e.id===selectedEstimationId);
  const project = projects.find(p=>p.id===(est?.projectId||selectedProjectId));
  const myGroups = groups.filter(g=>g.estimationId===selectedEstimationId);
  const myEstimators = estimators.filter(e=>e.estimationId===selectedEstimationId);

  if (!est) return null;

  const totalReqs = myGroups.reduce((acc,g)=>acc+reqs.filter(r=>r.groupId===g.id).length, 0);
  const canStart = est.status==='Neu' && myGroups.length>0 && totalReqs>0 && myEstimators.length>0;

  const TABS = [
    { id:'reqs', label:'Anforderungen' },
    { id:'estimators', label:'Schätzer' },
    ...(est.status!=='Neu' ? [{ id:'status', label:'Status & Fortschritt' }] : []),
  ];

  function toggleGroup(gid) {
    setExpandedGroups(prev=>({ ...prev, [gid]: !prev[gid] }));
  }

  // Status action bar
  function StatusActions() {
    if (est.status==='Neu') return (
      <div style={{ display:'flex', alignItems:'center', gap:12 }}>
        <span style={{ fontSize:13, color:C.t3 }}>{myEstimators.length} Schätzer · {totalReqs} Anforderungen</span>
        <Btn onClick={()=>setStartConfirm(true)} disabled={!canStart}>▶ Schätzung starten</Btn>
        {!canStart && <span style={{ fontSize:12, color:C.amber }}>Bitte Anforderungen und Schätzer hinzufügen</span>}
      </div>
    );
    if (est.status==='In Schätzung') return (
      <div style={{ display:'flex', gap:10 }}>
        <Btn variant="amber" onClick={()=>setForceConfirm(true)}>⏹ Schätzung beenden</Btn>
        <Btn variant="ghost" size="sm" onClick={()=>{ setSelectedEstimation(selectedEstimationId); onNav('estimator'); }}>👤 Schätzer-Ansicht</Btn>
      </div>
    );
    if (est.status==='Geschätzt') return (
      <Btn variant="lime" onClick={()=>onNav('consolidation')}>⊞ Konsolidierung starten</Btn>
    );
    if (est.status==='Abgeschlossen') return (
      <div style={{ display:'flex', gap:10 }}>
        <Btn variant="ghost" size="sm">↓ Excel-Export</Btn>
        <Btn variant="ghost" size="sm" onClick={()=>onNav('consolidation')}>Ergebnis anzeigen</Btn>
      </div>
    );
    return null;
  }

  return (
    <div style={{ minHeight:'100vh', background:C.bg1 }}>
      <Topbar onNav={onNav} user={USER} breadcrumbs={[
        { label:'Projekte', nav:()=>onNav('dashboard') },
        { label: project?.name, nav:()=>onNav('project') },
        { label: est.name },
      ]}/>

      <div style={{ maxWidth:960, margin:'0 auto', padding:'28px 28px 60px' }}>
        {/* Header */}
        <div style={{ display:'flex', alignItems:'flex-start', justifyContent:'space-between', marginBottom:24, gap:20 }}>
          <div>
            <div style={{ display:'flex', alignItems:'center', gap:10, marginBottom:6 }}>
              <h1 style={{ fontSize:20, fontWeight:800, color:C.t1, letterSpacing:'-0.02em' }}>{est.name}</h1>
              <Badge status={est.status}/>
            </div>
            <div style={{ fontSize:12, color:C.t3, fontFamily:'DM Mono' }}>Erstellt {fmtDate(est.createdAt)}</div>
          </div>
          <div style={{ display:'flex', alignItems:'center', gap:10, paddingTop:4 }}>
            <StatusActions/>
          </div>
        </div>

        {/* Tabs */}
        <Tabs tabs={TABS} active={tab} onChange={setTab}/>
        <div style={{ marginTop:24 }}>

          {/* ── TAB: Anforderungen ── */}
          {tab==='reqs' && (
            <div>
              {est.status==='Neu' && (
                <div style={{ marginBottom:16 }}>
                  <Btn size="sm" onClick={()=>setGroupModal(true)}>+ Gruppe hinzufügen</Btn>
                </div>
              )}
              {myGroups.length===0
                ? <Empty icon="◫" title="Keine Anforderungsgruppen" sub="Füge Gruppen und Anforderungen hinzu, um den Schätzprozess zu strukturieren."
                    action={est.status==='Neu'&&<Btn onClick={()=>setGroupModal(true)}>+ Gruppe hinzufügen</Btn>}/>
                : myGroups.map(g => {
                  const gReqs = reqs.filter(r=>r.groupId===g.id);
                  const exp = expandedGroups[g.id]!==false; // default open
                  return (
                    <Card key={g.id} style={{ marginBottom:12 }}>
                      {/* Group header */}
                      <div style={{ display:'flex', alignItems:'center', gap:10, padding:'14px 18px', cursor:'pointer' }}
                        onClick={()=>toggleGroup(g.id)}>
                        <span style={{ fontSize:14, color:C.t3, transform:exp?'none':'rotate(-90deg)', transition:'transform 0.15s', display:'inline-block' }}>▾</span>
                        <div style={{ flex:1 }}>
                          <span style={{ fontSize:14, fontWeight:700, color:C.t1 }}>{g.name}</span>
                          {g.desc && <span style={{ fontSize:12, color:C.t3, marginLeft:10 }}>{g.desc}</span>}
                        </div>
                        <span style={{ fontSize:12, color:C.t3 }}>{gReqs.length} Anforderung{gReqs.length!==1?'en':''}</span>
                        {est.status==='Neu' && (
                          <div style={{ display:'flex', gap:6 }} onClick={e=>e.stopPropagation()}>
                            <Btn size="sm" variant="ghost" onClick={()=>setReqModal(g.id)}>+ Anforderung</Btn>
                            <Btn size="sm" variant="danger" onClick={()=>deleteGroup(g.id)}>✕</Btn>
                          </div>
                        )}
                      </div>
                      {/* Requirements */}
                      {exp && gReqs.length===0 && (
                        <div style={{ padding:'8px 18px 14px', fontSize:13, color:C.t3 }}>
                          Noch keine Anforderungen.{est.status==='Neu'&&<> <span style={{ color:C.teal, cursor:'pointer' }} onClick={()=>setReqModal(g.id)}>Hinzufügen →</span></>}
                        </div>
                      )}
                      {exp && gReqs.map((r, i) => (
                        <div key={r.id}>
                          <HDivider/>
                          <div style={{ display:'flex', alignItems:'center', gap:12, padding:'11px 18px 11px 44px' }}>
                            <div style={{ flex:1 }}>
                              <div style={{ fontSize:13, fontWeight:600, color:C.t2 }}>{r.name}</div>
                              {r.desc && <div style={{ fontSize:12, color:C.t3, marginTop:2 }}>{r.desc}</div>}
                            </div>
                            {est.status==='Neu' && (
                              <Btn size="sm" variant="danger" onClick={()=>deleteReq(r.id)}>✕</Btn>
                            )}
                          </div>
                        </div>
                      ))}
                    </Card>
                  );
                })
              }
              {myGroups.length>0 && (
                <div style={{ marginTop:12, padding:'10px 16px', background:C.bg2, borderRadius:8, display:'flex', justifyContent:'flex-end', alignItems:'center', gap:8 }}>
                  <span style={{ fontSize:12, color:C.t3 }}>Gesamt:</span>
                  <span style={{ fontSize:14, fontWeight:700, color:C.t1, fontFamily:'DM Mono' }}>{totalReqs} Anforderungen</span>
                </div>
              )}
            </div>
          )}

          {/* ── TAB: Schätzer ── */}
          {tab==='estimators' && (
            <div style={{ maxWidth:600 }}>
              {est.status==='Neu' && (
                <div style={{ marginBottom:20 }}>
                  <Banner type="info">Füge E-Mail-Adressen der Schätzer hinzu. Nach dem Start erhält jeder Schätzer einen individuellen Invite-Link per E-Mail.</Banner>
                </div>
              )}
              {myEstimators.length>0 && (
                <Card style={{ marginBottom:16 }}>
                  {myEstimators.map((est2, i) => (
                    <div key={est2.id}>
                      {i>0 && <HDivider/>}
                      <div style={{ display:'flex', alignItems:'center', gap:12, padding:'13px 18px' }}>
                        <div style={{ width:32, height:32, borderRadius:'50%', background:C.purple+'60', display:'flex', alignItems:'center', justifyContent:'center', fontSize:12, fontWeight:700, color:C.t1, flexShrink:0 }}>
                          {est2.email.charAt(0).toUpperCase()}
                        </div>
                        <div style={{ flex:1 }}>
                          <div style={{ fontSize:13, fontWeight:600, color:C.t2 }}>{est2.email}</div>
                          {est.status!=='Neu' && (
                            <div style={{ marginTop:4 }}>
                              <ProgressBar value={est2.done} total={est2.total}/>
                            </div>
                          )}
                        </div>
                        {est.status!=='Neu' && <Badge status={est2.status} small/>}
                        {est.status==='Neu' && (
                          <Btn size="sm" variant="danger" onClick={()=>deleteEstimator(est2.id)}>✕</Btn>
                        )}
                        {est.status==='In Schätzung' && (
                          <Btn size="sm" variant="ghost">↗ Link</Btn>
                        )}
                      </div>
                    </div>
                  ))}
                </Card>
              )}
              {est.status==='Neu' && (
                <div style={{ display:'flex', gap:10 }}>
                  <Inp value={newEmail} onChange={setNewEmail} placeholder="schätzer@unternehmen.de"
                    onKeyDown={e=>{
                      if(e.key==='Enter'&&newEmail) {
                        addEstimator({ id:uid(), estimationId:selectedEstimationId, email:newEmail, status:'Offen', done:0, total:totalReqs });
                        setNewEmail('');
                      }
                    }}/>
                  <Btn onClick={()=>{
                    if(newEmail){ addEstimator({ id:uid(), estimationId:selectedEstimationId, email:newEmail, status:'Offen', done:0, total:totalReqs }); setNewEmail(''); }
                  }} disabled={!newEmail}>+ Hinzufügen</Btn>
                </div>
              )}
            </div>
          )}

          {/* ── TAB: Status ── */}
          {tab==='status' && (
            <div style={{ maxWidth:700 }}>
              <div style={{ display:'grid', gridTemplateColumns:'repeat(3,1fr)', gap:12, marginBottom:24 }}>
                {[
                  { label:'Abgeschlossen', val: myEstimators.filter(e=>e.status==='Abgeschlossen').length, color:C.lime },
                  { label:'In Bearbeitung', val: myEstimators.filter(e=>e.status==='In Bearbeitung').length, color:C.amber },
                  { label:'Offen', val: myEstimators.filter(e=>e.status==='Offen').length, color:C.t3 },
                ].map(s=>(
                  <div key={s.label} style={{ background:C.bg2, border:`1px solid ${C.border}`, borderRadius:10, padding:'16px 20px' }}>
                    <div style={{ fontSize:24, fontWeight:800, color:s.color, fontFamily:'DM Mono' }}>{s.val}</div>
                    <div style={{ fontSize:12, color:C.t3, marginTop:4 }}>{s.label}</div>
                  </div>
                ))}
              </div>
              <Card>
                <div style={{ padding:'12px 18px 10px', display:'grid', gridTemplateColumns:'1fr 120px 180px', gap:12, borderBottom:`1px solid ${C.border}` }}>
                  {['Schätzer','Status','Fortschritt'].map(h=><span key={h} style={{ fontSize:11, fontWeight:700, color:C.t3, textTransform:'uppercase', letterSpacing:'0.06em' }}>{h}</span>)}
                </div>
                {myEstimators.map((e2,i)=>(
                  <div key={e2.id}>
                    {i>0&&<HDivider/>}
                    <div style={{ padding:'13px 18px', display:'grid', gridTemplateColumns:'1fr 120px 180px', gap:12, alignItems:'center' }}>
                      <div style={{ fontSize:13, color:C.t2 }}>{e2.email}</div>
                      <Badge status={e2.status} small/>
                      <ProgressBar value={e2.done} total={e2.total}/>
                    </div>
                  </div>
                ))}
              </Card>
              {est.status==='In Schätzung' && (
                <div style={{ marginTop:16 }}>
                  <Banner type="info">Schätzwerte der einzelnen Schätzer sind erst nach Abschluss der Schätzphase einsehbar.</Banner>
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Modals */}
      {groupModal && (
        <Modal title="Neue Anforderungsgruppe" onClose={()=>setGroupModal(false)}>
          <div style={{ display:'flex', flexDirection:'column', gap:14 }}>
            <Field label="Bezeichnung" required><Inp value={newGroupForm.name} onChange={v=>setNewGroupForm(f=>({...f,name:v}))} placeholder="z. B. Frontend" autoFocus/></Field>
            <Field label="Beschreibung"><Inp value={newGroupForm.desc} onChange={v=>setNewGroupForm(f=>({...f,desc:v}))} placeholder="Optional"/></Field>
          </div>
          <div style={{ display:'flex', justifyContent:'flex-end', gap:10, marginTop:22 }}>
            <Btn variant="ghost" onClick={()=>setGroupModal(false)}>Abbrechen</Btn>
            <Btn onClick={()=>{
              addGroup({ id:uid(), estimationId:selectedEstimationId, ...newGroupForm });
              setNewGroupForm({ name:'', desc:'' }); setGroupModal(false);
            }} disabled={!newGroupForm.name}>Erstellen</Btn>
          </div>
        </Modal>
      )}
      {reqModal && (
        <Modal title="Neue Anforderung" onClose={()=>setReqModal(null)}>
          <div style={{ display:'flex', flexDirection:'column', gap:14 }}>
            <Field label="Bezeichnung" required><Inp value={newReqForm.name} onChange={v=>setNewReqForm(f=>({...f,name:v}))} placeholder="z. B. Login & Authentifizierung" autoFocus/></Field>
            <Field label="Beschreibung"><Txa value={newReqForm.desc} onChange={v=>setNewReqForm(f=>({...f,desc:v}))} placeholder="Optional" rows={2}/></Field>
          </div>
          <div style={{ display:'flex', justifyContent:'flex-end', gap:10, marginTop:22 }}>
            <Btn variant="ghost" onClick={()=>setReqModal(null)}>Abbrechen</Btn>
            <Btn onClick={()=>{
              addReq({ id:uid(), groupId:reqModal, ...newReqForm });
              setNewReqForm({ name:'', desc:'' }); setReqModal(null);
            }} disabled={!newReqForm.name}>Erstellen</Btn>
          </div>
        </Modal>
      )}
      {startConfirm && (
        <Confirm message={`Die Schätzanforderung wird gestartet. Alle ${myEstimators.length} Schätzer erhalten einen Invite-Link per E-Mail.`}
          onConfirm={()=>{ advanceStatus(selectedEstimationId,'In Schätzung'); setStartConfirm(false); setTab('status'); }}
          onCancel={()=>setStartConfirm(false)}/>
      )}
      {forceConfirm && (
        <Confirm
          message="Alle offenen Schätzdurchführungen werden automatisch abgeschlossen. Die Schätzanforderung wechselt in den Status 'Geschätzt'."
          onConfirm={()=>{ advanceStatus(selectedEstimationId,'Geschätzt'); setForceConfirm(false); }}
          onCancel={()=>setForceConfirm(false)}/>
      )}
    </div>
  );
}

// ─── Estimator View ───────────────────────────────────────────────────────────

function EstimatorScreen({ groups, reqs, estimations, selectedEstimationId, onNav }) {
  const est = estimations.find(e=>e.id===selectedEstimationId) || estimations.find(e=>e.id===2);
  const myGroups = groups.filter(g=>g.estimationId===(est?.id||2));
  const [values, setValues] = useState(() => {
    const init = {};
    reqs.filter(r=>myGroups.some(g=>g.id===r.groupId)).forEach(r=>{
      init[r.id] = LISA_DONE.has(r.id) ? { pt: INIT_EVAL[r.id]?.['lisa.weber@example.com']?.pt||'', comment: INIT_EVAL[r.id]?.['lisa.weber@example.com']?.comment||'' } : { pt:'', comment:'' };
    });
    return init;
  });
  const [submitted, setSubmitted] = useState(false);
  const [warnModal, setWarnModal] = useState(false);

  const allReqs = reqs.filter(r=>myGroups.some(g=>g.id===r.groupId));
  const filled = allReqs.filter(r=>values[r.id]?.pt!=='').length;
  const totalPT = allReqs.reduce((acc,r)=>acc+(Number(values[r.id]?.pt)||0), 0);

  function groupTotal(gid) {
    return reqs.filter(r=>r.groupId===gid).reduce((acc,r)=>acc+(Number(values[r.id]?.pt)||0),0);
  }

  function handleSubmit() {
    if (filled < allReqs.length) { setWarnModal(true); return; }
    setSubmitted(true);
  }

  if (submitted) return (
    <div style={{ minHeight:'100vh', background:C.bg1, display:'flex', flexDirection:'column', alignItems:'center', justifyContent:'center', gap:20 }}>
      <div style={{ fontSize:40 }}>✓</div>
      <h2 style={{ fontSize:20, fontWeight:700, color:C.lime }}>Schätzdurchführung abgeschlossen</h2>
      <p style={{ color:C.t3, fontSize:14 }}>Ihre Schätzung wurde erfolgreich übermittelt.</p>
      <Btn variant="ghost" onClick={()=>setSubmitted(false)}>Ansicht öffnen</Btn>
    </div>
  );

  return (
    <div style={{ minHeight:'100vh', background:C.bg1 }}>
      {/* Invite-link style minimal header */}
      <div style={{ background:C.bg2, borderBottom:`1px solid ${C.border}`, padding:'0 28px', height:54, display:'flex', alignItems:'center', justifyContent:'space-between' }}>
        <div style={{ display:'flex', alignItems:'center', gap:8 }}>
          <div style={{ width:26, height:26, borderRadius:6, background:C.orange, display:'flex', alignItems:'center', justifyContent:'center', fontSize:13, fontWeight:800, color:'#fff' }}>S</div>
          <span style={{ fontWeight:700, fontSize:14, color:C.t1 }}>Schätztool</span>
        </div>
        <div style={{ display:'flex', alignItems:'center', gap:14 }}>
          <span style={{ fontSize:13, color:C.t3 }}>lisa.weber@example.com</span>
          <Btn variant="ghost" size="sm" onClick={()=>onNav('estimation')}>← Zurück (Demo)</Btn>
        </div>
      </div>

      <div style={{ maxWidth:760, margin:'0 auto', padding:'32px 28px 80px' }}>
        {/* Header */}
        <div style={{ marginBottom:24 }}>
          <div style={{ fontSize:11, fontWeight:700, color:C.t3, textTransform:'uppercase', letterSpacing:'0.07em', marginBottom:6 }}>Schätzdurchführung</div>
          <h1 style={{ fontSize:20, fontWeight:800, color:C.t1, letterSpacing:'-0.02em', marginBottom:8 }}>{est?.name}</h1>
          <div style={{ display:'flex', alignItems:'center', gap:14 }}>
            <ProgressBar value={filled} total={allReqs.length}/>
            <span style={{ fontSize:13, color:C.t2, whiteSpace:'nowrap' }}>{filled} von {allReqs.length} geschätzt</span>
          </div>
        </div>
        <Banner type="info" style={{ marginBottom:20 }}>
          Bitte schätzen Sie den Aufwand jeder Anforderung in <strong>Personentagen (PT)</strong>. Kommentare sind optional.
        </Banner>
        <div style={{ marginBottom:20 }}/>

        {myGroups.map(g=>{
          const gReqs = reqs.filter(r=>r.groupId===g.id);
          const gt = groupTotal(g.id);
          return (
            <div key={g.id} style={{ marginBottom:20 }}>
              {/* Group header */}
              <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:10 }}>
                <div>
                  <span style={{ fontSize:14, fontWeight:700, color:C.t1 }}>{g.name}</span>
                  {g.desc && <span style={{ fontSize:12, color:C.t3, marginLeft:10 }}>{g.desc}</span>}
                </div>
                <span style={{ fontSize:12, color:C.t3 }}>Summe: <span style={{ fontFamily:'DM Mono', color:gt>0?C.t1:C.t3 }}>{gt||'—'} PT</span></span>
              </div>
              <Card>
                {gReqs.map((r,i)=>{
                  const v = values[r.id]||{ pt:'', comment:'' };
                  const hasPt = v.pt!=='';
                  return (
                    <div key={r.id}>
                      {i>0&&<HDivider/>}
                      <div style={{ padding:'16px 18px' }}>
                        <div style={{ display:'flex', alignItems:'flex-start', gap:16, marginBottom: v.comment!==undefined ? 10 : 0 }}>
                          <div style={{ flex:1 }}>
                            <div style={{ fontSize:14, fontWeight:600, color: hasPt?C.t1:C.t2 }}>{r.name}</div>
                            {r.desc && <div style={{ fontSize:12, color:C.t3, marginTop:2 }}>{r.desc}</div>}
                          </div>
                          <div style={{ display:'flex', alignItems:'center', gap:8, flexShrink:0 }}>
                            <NumInp value={v.pt} onChange={pt=>setValues(prev=>({ ...prev, [r.id]:{ ...prev[r.id], pt } }))}/>
                            <span style={{ fontSize:12, color:C.t3 }}>PT</span>
                          </div>
                        </div>
                        <Txa value={v.comment}
                          onChange={comment=>setValues(prev=>({ ...prev, [r.id]:{ ...prev[r.id], comment } }))}
                          placeholder="Kommentar (optional) …" rows={1}
                          style={{ fontSize:12, marginTop:6 }}/>
                      </div>
                    </div>
                  );
                })}
              </Card>
            </div>
          );
        })}

        {/* Total + submit */}
        <div style={{ position:'sticky', bottom:0, background:C.bg1, borderTop:`1px solid ${C.border}`, padding:'16px 0', display:'flex', alignItems:'center', justifyContent:'space-between', marginTop:8 }}>
          <div>
            <span style={{ fontSize:13, color:C.t3 }}>Gesamtaufwand: </span>
            <span style={{ fontSize:18, fontWeight:800, color:C.t1, fontFamily:'DM Mono' }}>{totalPT} PT</span>
          </div>
          <div style={{ display:'flex', gap:10 }}>
            <Btn variant="ghost">Zwischenspeichern</Btn>
            <Btn variant="lime" onClick={handleSubmit}>Schätzung abschließen ✓</Btn>
          </div>
        </div>
      </div>

      {warnModal && (
        <Modal title="Unvollständige Schätzung" onClose={()=>setWarnModal(false)} width={420}>
          <Banner type="warn">{allReqs.length - filled} Anforderung{allReqs.length-filled!==1?'en':''} noch nicht geschätzt. Möchten Sie trotzdem abschließen?</Banner>
          <div style={{ display:'flex', justifyContent:'flex-end', gap:10, marginTop:20 }}>
            <Btn variant="ghost" onClick={()=>setWarnModal(false)}>Zurück</Btn>
            <Btn variant="amber" onClick={()=>{ setWarnModal(false); setSubmitted(true); }}>Trotzdem abschließen</Btn>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── Consolidation View ───────────────────────────────────────────────────────

function ConsolidationScreen({ groups, reqs, estimations, estimators, evalData, onNav, selectedEstimationId }) {
  const estId = selectedEstimationId===3 ? 3 : 3;
  const est = estimations.find(e=>e.id===estId)||estimations.find(e=>e.id===3);
  const myGroups = groups.filter(g=>g.estimationId===est?.id);
  const myEstimators = estimators.filter(e=>e.estimationId===est?.id);
  const estEmails = myEstimators.map(e=>e.email);

  const [finals, setFinals] = useState({ ...INIT_FINAL });
  const [closeConfirm, setCloseConfirm] = useState(false);
  const [closed, setClosed] = useState(est?.status==='Abgeschlossen');

  const totalFinal = Object.values(finals).reduce((a,b)=>a+(Number(b)||0),0);

  function groupFinalTotal(gid) {
    return reqs.filter(r=>r.groupId===gid).reduce((acc,r)=>acc+(Number(finals[r.id])||0),0);
  }

  return (
    <div style={{ minHeight:'100vh', background:C.bg1 }}>
      <Topbar onNav={onNav} user={USER} breadcrumbs={[
        { label:'Projekte', nav:()=>onNav('dashboard') },
        { label:'ERP-Modernisierung', nav:()=>onNav('project') },
        { label: est?.name, nav:()=>onNav('estimation') },
        { label:'Konsolidierung' },
      ]}/>
      <div style={{ maxWidth:1100, margin:'0 auto', padding:'28px 28px 80px' }}>
        <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:24 }}>
          <div>
            <h1 style={{ fontSize:20, fontWeight:800, color:C.t1, letterSpacing:'-0.02em', marginBottom:4 }}>Konsolidierung</h1>
            <div style={{ fontSize:14, color:C.t3 }}>{est?.name} · {myEstimators.length} Schätzer</div>
          </div>
          {!closed && (
            <div style={{ display:'flex', gap:10 }}>
              <Btn variant="ghost" size="sm">↓ Excel-Export</Btn>
              <Btn variant="lime" onClick={()=>setCloseConfirm(true)}>Schätzanforderung abschließen</Btn>
            </div>
          )}
          {closed && <Badge status="Abgeschlossen"/>}
        </div>

        {closed && <div style={{ marginBottom:20 }}><Banner type="success">Schätzanforderung abgeschlossen. Keine weiteren Änderungen möglich.</Banner></div>}

        {myGroups.map(g=>{
          const gReqs = reqs.filter(r=>r.groupId===g.id);
          const gFinalTot = groupFinalTotal(g.id);
          return (
            <div key={g.id} style={{ marginBottom:28 }}>
              <div style={{ display:'flex', alignItems:'center', justifyContent:'space-between', marginBottom:10 }}>
                <div style={{ fontSize:14, fontWeight:700, color:C.t1 }}>{g.name}</div>
                <div style={{ fontSize:12, color:C.t3 }}>Gruppensumme: <span style={{ fontFamily:'DM Mono', color:gFinalTot>0?C.lime:C.t3 }}>{gFinalTot||'—'} PT</span></div>
              </div>
              {/* Table */}
              <div style={{ overflowX:'auto' }}>
                <table style={{ width:'100%', borderCollapse:'separate', borderSpacing:0, background:C.bg2, borderRadius:10, border:`1px solid ${C.border}`, fontSize:13 }}>
                  <thead>
                    <tr style={{ borderBottom:`1px solid ${C.border}` }}>
                      <th style={{ padding:'10px 16px', textAlign:'left', color:C.t3, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em', width:'28%' }}>Anforderung</th>
                      {estEmails.map(em=>(
                        <th key={em} style={{ padding:'10px 12px', textAlign:'center', color:C.t3, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em' }}>
                          {em.split('@')[0].split('.').map(s=>s.charAt(0).toUpperCase()+s.slice(1)).join(' ')}
                        </th>
                      ))}
                      <th style={{ padding:'10px 10px', textAlign:'center', color:C.teal, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em' }}>Min</th>
                      <th style={{ padding:'10px 10px', textAlign:'center', color:C.teal, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em' }}>Ø</th>
                      <th style={{ padding:'10px 10px', textAlign:'center', color:C.teal, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em' }}>Max</th>
                      <th style={{ padding:'10px 14px', textAlign:'center', color:C.lime, fontWeight:700, fontSize:11, textTransform:'uppercase', letterSpacing:'0.06em' }}>Final (PT)</th>
                    </tr>
                  </thead>
                  <tbody>
                    {gReqs.map((r,i)=>{
                      const vals = estEmails.map(em=>evalData[r.id]?.[em]?.pt).filter(v=>v!=null);
                      const mn = vals.length ? Math.min(...vals) : '—';
                      const av = vals.length ? avg(vals) : '—';
                      const mx = vals.length ? Math.max(...vals) : '—';
                      return (
                        <tr key={r.id} style={{ borderTop: i>0?`1px solid ${C.border}`:'none' }}>
                          <td style={{ padding:'13px 16px' }}>
                            <div style={{ fontWeight:600, color:C.t2 }}>{r.name}</div>
                            {r.desc && <div style={{ fontSize:11, color:C.t3, marginTop:2 }}>{r.desc}</div>}
                            {/* Comments */}
                            {estEmails.map(em=>evalData[r.id]?.[em]?.comment).filter(Boolean).map((c,ci)=>(
                              <div key={ci} style={{ fontSize:11, color:C.purple+'dd', marginTop:4, fontStyle:'italic' }}>"{c}"</div>
                            ))}
                          </td>
                          {estEmails.map(em=>(
                            <td key={em} style={{ padding:'13px 12px', textAlign:'center', fontFamily:'DM Mono' }}>
                              <span style={{ color: evalData[r.id]?.[em]?.pt!=null ? C.t1 : C.t3 }}>
                                {evalData[r.id]?.[em]?.pt!=null ? evalData[r.id][em].pt : '—'}
                              </span>
                            </td>
                          ))}
                          <td style={{ padding:'13px 10px', textAlign:'center', fontFamily:'DM Mono', color:C.teal }}>{mn}</td>
                          <td style={{ padding:'13px 10px', textAlign:'center', fontFamily:'DM Mono', color:C.teal }}>{av}</td>
                          <td style={{ padding:'13px 10px', textAlign:'center', fontFamily:'DM Mono', color:C.teal }}>{mx}</td>
                          <td style={{ padding:'10px 14px', textAlign:'center' }}>
                            {closed
                              ? <span style={{ fontFamily:'DM Mono', fontWeight:700, color:C.lime }}>{finals[r.id]||'—'}</span>
                              : <NumInp value={finals[r.id]||''} onChange={v=>setFinals(f=>({...f,[r.id]:v}))}
                                  style={{ width:64, background:C.bg1+'cc' }}/>
                            }
                          </td>
                        </tr>
                      );
                    })}
                    {/* Group subtotal */}
                    <tr style={{ borderTop:`1px solid ${C.border2}`, background:C.bg1+'80' }}>
                      <td colSpan={1+estEmails.length+3} style={{ padding:'10px 16px', textAlign:'right', fontSize:12, color:C.t3, fontWeight:600 }}>Gruppengesamt</td>
                      <td style={{ padding:'10px 14px', textAlign:'center', fontFamily:'DM Mono', fontWeight:700, color:C.lime }}>{gFinalTot||'—'}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          );
        })}

        {/* Total row */}
        <div style={{ display:'flex', justifyContent:'flex-end', marginTop:8 }}>
          <div style={{ background:C.bg2, border:`1px solid ${C.lime}40`, borderRadius:10, padding:'16px 24px', display:'flex', gap:20, alignItems:'center' }}>
            <span style={{ fontSize:13, color:C.t3 }}>Gesamtaufwand (final):</span>
            <span style={{ fontSize:22, fontWeight:800, color:C.lime, fontFamily:'DM Mono' }}>{totalFinal} PT</span>
          </div>
        </div>
      </div>

      {closeConfirm && (
        <Confirm message="Die Schätzanforderung wird abgeschlossen. Danach sind keine Änderungen mehr möglich."
          onConfirm={()=>{ setClosed(true); setCloseConfirm(false); }}
          onCancel={()=>setCloseConfirm(false)}/>
      )}
    </div>
  );
}

// ─── App ──────────────────────────────────────────────────────────────────────

function App() {
  const [screen, setScreen] = useState('login');
  const [selectedProjectId, setSelectedProjectId] = useState(1);
  const [selectedEstimationId, setSelectedEstimationId] = useState(2);
  const [projects, setProjects] = useState(INIT_PROJECTS);
  const [estimations, setEstimations] = useState(INIT_ESTIMATIONS);
  const [groups, setGroups] = useState(INIT_GROUPS);
  const [reqs, setReqs] = useState(INIT_REQS);
  const [estimators, setEstimators] = useState(INIT_ESTIMATORS);
  const [evalData] = useState(INIT_EVAL);

  function onNav(s) {
    // When navigating to consolidation, use estimation 3
    if (s==='consolidation') setSelectedEstimationId(prev=>prev===3?3:3);
    setScreen(s);
  }

  const props = {
    projects, estimations, groups, reqs, estimators, evalData,
    onNav, selectedProjectId, selectedEstimationId,
    setSelectedProject: setSelectedProjectId,
    setSelectedEstimation: setSelectedEstimationId,
    addProject: p => setProjects(ps=>[...ps, p]),
    addEstimation: e => setEstimations(es=>[...es, e]),
    deleteEstimation: id => setEstimations(es=>es.filter(e=>e.id!==id)),
    addGroup: g => setGroups(gs=>[...gs, g]),
    deleteGroup: id => { setGroups(gs=>gs.filter(g=>g.id!==id)); setReqs(rs=>rs.filter(r=>r.groupId!==id)); },
    addReq: r => setReqs(rs=>[...rs, r]),
    deleteReq: id => setReqs(rs=>rs.filter(r=>r.id!==id)),
    addEstimator: e => setEstimators(es=>[...es, e]),
    deleteEstimator: id => setEstimators(es=>es.filter(e=>e.id!==id)),
    advanceStatus: (id, status) => setEstimations(es=>es.map(e=>e.id===id?{...e,status}:e)),
  };

  return (
    <>
      {screen==='login'         && <LoginScreen {...props}/>}
      {screen==='dashboard'     && <DashboardScreen {...props}/>}
      {screen==='project'       && <ProjectDetailScreen {...props}/>}
      {screen==='estimation'    && <EstimationDetailScreen {...props}/>}
      {screen==='estimator'     && <EstimatorScreen {...props}/>}
      {screen==='consolidation' && <ConsolidationScreen {...props}/>}
    </>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<App/>);
