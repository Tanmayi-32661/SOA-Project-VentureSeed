import React, { useEffect, useState } from "react";
import { Routes, Route, Link, Navigate, Outlet, useLocation, useNavigate, useParams } from "react-router-dom";
import { ArrowRight, Heart, LogIn, LogOut, Plus, Search, ShieldCheck, Sprout, Target, TrendingUp, Users, Wallet, Zap } from "lucide-react";
import { UserCircle } from "lucide-react";
import { base44, currentUser } from "./api/base44Client";
import { subscribeToCampaign } from "./realtime";
import LoadBalancerDemo from "./LoadBalancerDemo";

const money = n => `₹${Number(n || 0).toLocaleString("en-IN")}`;
const pct = (a,b) => b ? Math.min(100, Math.round(a / b * 100)) : 0;

function Nav() {
  const [, refresh] = useState(0);
  const user = currentUser();
  return <header className="nav">
    <Link className="brand" to="/"><Sprout/> VentureSeed</Link>
    <nav>
      <Link to="/explore">Explore</Link>
      <Link to="/how-it-works">How it works</Link>
      <Link to="/about">About</Link>
      <Link to="/load-balancer">Load Balancer</Link>
      {user?.account_type === "CREATOR" && <Link to="/create">Create Campaign</Link>}
      {user ? <><div className="profile"><UserCircle/><span><strong>{user.full_name || "User"}</strong><small>{user.email}</small></span></div><button className="linkbtn" onClick={() => {base44.auth.logout(); refresh(x=>x+1); location.href="/";}}>Logout</button></> :
        <><Link to="/login">Login</Link><Link to="/register">Sign up</Link></>}
    </nav>
  </header>;
}

function Footer() {
  return <footer>© 2026 VentureSeed · Digital Capital Campaign & Micro-Contribution Management Engine</footer>;
}

function Layout({children}) { return <><Nav/>{children}<Footer/></>; }

function Home() {
  const [campaigns,setCampaigns]=useState([]);
  const [accountMessage,setAccountMessage]=useState(() => sessionStorage.getItem("ventureseed_account_message"));
  const user=currentUser();
  useEffect(()=>{if(accountMessage){sessionStorage.removeItem("ventureseed_account_message");}},[accountMessage]);
  useEffect(()=>{base44.entities.Campaign.list("-currentAmount",100).then(setCampaigns).catch(()=>{});},[]);
  const active=campaigns.filter(c=>c.status==="ACTIVE");
  const raised=campaigns.reduce((s,c)=>s+Number(c.currentAmount||0),0);
  const backers=campaigns.reduce((s,c)=>s+Number(c.backersCount||0),0);
  return <Layout>
    {user && <section className="welcome"><div><span className="eyebrow">{accountMessage ? "Account update" : "Your VentureSeed profile"}</span><h2>{accountMessage || `Welcome back, ${user.full_name || "User"}!`}</h2><p>{user.email}</p></div><UserCircle/></section>}
    <section className="hero">
      <span className="pill"><Sprout/> Micro-contribution management engine</span>
      <h1>Turn Great Ideas Into <b>Funded Reality</b></h1>
      <p>Support innovative startups, meaningful non-profits, and ambitious projects through secure micro-contributions.</p>
      <div className="actions">{user ? <><Link className="btn" to="/explore">Explore Campaigns <ArrowRight/></Link>{user.account_type === "CREATOR" ? <Link className="btn secondary" to="/create">Start a Campaign</Link> : <Link className="btn secondary" to="/explore">Explore as Backer</Link>}</> : <><Link className="btn" to="/login">Log in to Explore <ArrowRight/></Link><Link className="btn secondary" to="/register">Sign up to Start a Campaign</Link></>}</div>
    </section>
    <section className="stats">
      <Stat icon={<TrendingUp/>} label="Total Funds Raised" value={money(raised)}/>
      <Stat icon={<Target/>} label="Active Campaigns" value={active.length}/>
      <Stat icon={<Users/>} label="Total Backers" value={backers}/>
      <Stat icon={<ShieldCheck/>} label="Micro-contribution" value="₹100+" />
    </section>
    <section className="section">
      <div className="sectionhead"><div><h2>Featured Campaigns</h2><p>Campaigns raising right now.</p></div><Link to="/explore">View all →</Link></div>
      <div className="grid">{active.slice(0,6).map(c=><CampaignCard key={c.id} c={c}/>)}</div>
      {!active.length && <Empty text="No active campaigns yet. Be the first to start one!"/>}
    </section>
    <section className="features">
      <Feature icon={<ShieldCheck/>} title="Secure & Trusted" text="JWT authentication with role-based access for backers and creators."/>
      <Feature icon={<Zap/>} title="Real-time Updates" text="Funding progress updates live as backers contribute."/>
      <Feature icon={<Heart/>} title="Micro-contributions" text="Support campaigns from as little as ₹100."/>
    </section>
  </Layout>;
}

function Stat({icon,label,value}) { return <div className="stat"><span>{icon}</span><strong>{value}</strong><small>{label}</small></div>; }
function Feature({icon,title,text}) { return <div className="feature"><span>{icon}</span><h3>{title}</h3><p>{text}</p></div>; }
function Empty({text}) { return <div className="empty">{text}</div>; }

function CampaignCard({c}) {
  return <Link className="card" to={`/campaign/${c.id}`}>
    <div className="cover">{c.imageUrl ? <img src={c.imageUrl}/> : <Sprout/>}</div>
    <div className="cardbody"><span className="tag">{c.category}</span><h3>{c.title}</h3><p>{c.shortDescription}</p>
      <div className="progress"><i style={{width:`${pct(c.currentAmount,c.targetAmount)}%`}}/></div>
      <div className="row"><strong>{money(c.currentAmount)}</strong><span>{pct(c.currentAmount,c.targetAmount)}%</span></div>
      <small>{c.backersCount || 0} backers · Goal {money(c.targetAmount)}</small>
    </div>
  </Link>;
}

function Explore() {
  const [all,setAll]=useState([]),[q,setQ]=useState(""),[cat,setCat]=useState("All");
  const cats=["All","Technology","Healthcare","Education","Environment","Social Impact","Business","Creative","Non-Profit"];
  useEffect(()=>{base44.entities.Campaign.list("-created_date",200).then(setAll).catch(()=>{});},[]);
  const list=all.filter(c=>(c.status==="ACTIVE"||c.status==="COMPLETED")&&(cat==="All"||c.category===cat)&&
    (!q||`${c.title} ${c.shortDescription} ${c.creatorName} ${c.location}`.toLowerCase().includes(q.toLowerCase())));
  return <Layout><main className="section"><h1>Explore Campaigns</h1><p>Discover and support campaigns that matter to you.</p>
    <div className="filters"><div className="search"><Search/><input placeholder="Search by title, creator, or location..." value={q} onChange={e=>setQ(e.target.value)}/></div></div>
    <div className="chips">{cats.map(x=><button className={cat===x?"active":""} onClick={()=>setCat(x)} key={x}>{x}</button>)}</div>
    <p className="muted">{list.length} campaign{list.length===1?"":"s"} found</p><div className="grid">{list.map(c=><CampaignCard key={c.id} c={c}/>)}</div>
    {!list.length&&<Empty text="No campaigns found. Try another search or category."/>}
  </main></Layout>;
}

function CampaignDetails() {
  const {id}=useParams(); const [c,setC]=useState(null),[pageError,setPageError]=useState(""),[contrib,setContrib]=useState([]),[amount,setAmount]=useState(100),[method,setMethod]=useState("UPI"),[loading,setLoading]=useState(false),[message,setMessage]=useState("");
  const user=currentUser();
  // Campaign details are the source of truth. Supplementary services must not
  // hide the campaign or its funding form when their endpoints are unavailable.
  const load=()=>base44.entities.Campaign.get(id).then(a=>{
    setC(a);
    base44.entities.Contribution.filter({campaignId:id}).then(setContrib).catch(()=>setContrib([]));
  }).catch(error=>{setC(null);setPageError(error.status===401?"The API Gateway rejected the campaign request (401). Restart the updated API Gateway, then sign in again.":error.status===404?"This campaign ID was not found by Campaign Service.":`Campaign Service could not load this campaign: ${error.message}`)});
  useEffect(()=>{load(); const unsub=subscribeToCampaign(id,()=>load()); return unsub;},[id]);
  if(!c) return <Layout><main className="section"><Empty text={pageError||"Loading campaign…"}/></main></Layout>;
  const can=c.status==="ACTIVE";
  async function contribute(e){e.preventDefault(); if(!user){location.href="/login";return;} setLoading(true);setMessage("");try{await base44.entities.Contribution.create({campaignId:Number(id),amount:Number(amount),paymentMethod:method,backerName:user.full_name});setMessage("Contribution successful!");await load();}catch(e){setMessage(e.message)}finally{setLoading(false)}}
  return <Layout><main className="detail">
    <Link to="/explore">← Back to Explore</Link><div className="detailgrid"><div>
      <div className="bigcover">{c.imageUrl?<img src={c.imageUrl}/>:<Sprout/>}</div><span className="tag">{c.category}</span><h1>{c.title}</h1><p>{c.shortDescription}</p><p><b>by {c.creatorName}</b>{c.location?` · ${c.location}`:""}</p>
      <h2>The Story</h2><p className="story">{c.description||c.shortDescription}</p>
      <h2>Recent Contributions</h2>{contrib.map(x=><div className="contribution" key={x.id}><span><Users/> {x.backerName} contributed<br/><small>{x.paymentMethod}</small></span><b>{money(x.amount)}</b></div>)}{!contrib.length&&<Empty text="No contributions yet."/>}
    </div>
    <aside className="fundbox"><strong className="raised">{money(c.currentAmount)}</strong><span>raised of {money(c.targetAmount)} goal</span><div className="progress"><i style={{width:`${pct(c.currentAmount,c.targetAmount)}%`}}/></div><div className="fundstats"><div><b>{c.backersCount||0}</b><small>backers</small></div><div><b>{pct(c.currentAmount,c.targetAmount)}%</b><small>funded</small></div></div>
      {can?<form onSubmit={contribute}><h3>Contribute</h3><input type="number" min={c.minimumContribution||100} value={amount} onChange={e=>setAmount(e.target.value)}/><select value={method} onChange={e=>setMethod(e.target.value)}><option>UPI</option><option>CARD</option><option>NET_BANKING</option><option>WALLET</option></select><button className="btn" disabled={loading}>{loading?"Processing...":"Contribute Now"}</button>{message&&<p className="notice">{message}</p>}</form>:<p>Not accepting contributions</p>}
      <small>🔒 Secure mock payment · No real charges</small>
    </aside></div>
  </main></Layout>;
}

function Login() {
  const [email,setEmail]=useState(""),[password,setPassword]=useState(""),[error,setError]=useState("");
  const location=useLocation(),navigate=useNavigate();
  async function submit(e){e.preventDefault();try{const data=await base44.auth.loginViaEmailPassword(email,password);sessionStorage.setItem("ventureseed_account_message",`Welcome back, ${data.user?.full_name || "User"}!`);const from=location.state?.from;navigate(from?`${from.pathname}${from.search}${from.hash}`:"/",{replace:true});}catch(e){setError(e.message)}}
  return <Auth title="Welcome back"><form onSubmit={submit}>{error&&<p className="error">{error}</p>}<input type="email" placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} required/><input type="password" placeholder="Password" value={password} onChange={e=>setPassword(e.target.value)} required/><button className="btn"><LogIn/> Log in</button></form><p>Don't have an account? <Link to="/register">Create one</Link></p></Auth>;
}

function Register() {
  const [name,setName]=useState(""),[phone,setPhone]=useState(""),[role,setRole]=useState("BACKER"),[email,setEmail]=useState(""),[password,setPassword]=useState(""),[confirm,setConfirm]=useState(""),[error,setError]=useState("");
  const location=useLocation(),navigate=useNavigate();
  async function submit(e){e.preventDefault();if(!/^[0-9]{10}$/.test(phone)){setError("Phone number must contain exactly 10 digits.");return}if(password!==confirm){setError("Passwords do not match");return}try{await base44.auth.register({email,password,fullName:name,phone,role});await base44.auth.loginViaEmailPassword(email,password);sessionStorage.setItem("ventureseed_account_message",`Account created successfully. Welcome, ${name}!`);const from=location.state?.from;navigate(from?`${from.pathname}${from.search}${from.hash}`:"/",{replace:true});}catch(e){setError(e.message)}}
  return <Auth title="Create your account"><form onSubmit={submit}>{error&&<p className="error">{error}</p>}<input placeholder="Full Name" value={name} onChange={e=>setName(e.target.value)} required/><input type="tel" inputMode="numeric" pattern="[0-9]{10}" minLength="10" maxLength="10" placeholder="10-digit phone number" value={phone} onChange={e=>setPhone(e.target.value.replace(/\D/g,"").slice(0,10))} required/><div className="role"><button type="button" className={role==="BACKER"?"selected":""} onClick={()=>setRole("BACKER")}>❤️ Back campaigns</button><button type="button" className={role==="CREATOR"?"selected":""} onClick={()=>setRole("CREATOR")}>🌱 Launch campaigns</button></div><input type="email" placeholder="Email" value={email} onChange={e=>setEmail(e.target.value)} required/><input type="password" placeholder="Password (8+ characters)" value={password} onChange={e=>setPassword(e.target.value)} required/><input type="password" placeholder="Confirm Password" value={confirm} onChange={e=>setConfirm(e.target.value)} required/><button className="btn"><Plus/> Create account</button></form><p>Already have an account? <Link to="/login">Log in</Link></p></Auth>;
}

function Auth({title,children}) { return <main className="auth"><div className="authbox"><Sprout/><h1>{title}</h1>{children}</div></main>; }

function CreateCampaign() {
  const [form,setForm]=useState({title:"",shortDescription:"",description:"",category:"Education",location:"",creatorName:currentUser()?.full_name||"",targetAmount:100000,minimumContribution:100,endDate:"2026-12-31T23:59:59"});
  const [campaign,setCampaign]=useState(null),[msg,setMsg]=useState(""),[launching,setLaunching]=useState(false);
  const update=(k,v)=>setForm({...form,[k]:v});
  async function submit(e){e.preventDefault();try{const c=await base44.entities.Campaign.create({...form,targetAmount:Number(form.targetAmount),minimumContribution:Number(form.minimumContribution)});setCampaign(c);setMsg(`Campaign created with ID ${c.id}. Launch it when ready.`);}catch(e){setMsg(e.message)}}
  async function launch(){setLaunching(true);try{const c=await base44.entities.Campaign.launch(campaign.id);setCampaign(c);setMsg("Campaign launched. Backers can now see and support it.");}catch(e){setMsg(e.message)}finally{setLaunching(false)}}
  return <Layout><main className="section narrow"><h1>Create Campaign</h1><form onSubmit={submit} className="formgrid">{Object.entries(form).map(([k,v])=><label key={k}>{k}<input value={v} onChange={e=>update(k,e.target.value)} required={["title","shortDescription","targetAmount"].includes(k)}/></label>)}<button className="btn" disabled={!!campaign}>Create Campaign</button>{campaign?.status==="PENDING"&&<button type="button" className="btn secondary" onClick={launch} disabled={launching}>{launching?"Launching...":"Launch Campaign"}</button>}{msg&&<p className="notice">{msg}</p>}</form></main></Layout>;
}

function About(){return <Layout><main className="section narrow"><span className="pill"><Sprout/> About VentureSeed</span><h1>Capital for the bold</h1><p>VentureSeed is a digital capital campaign platform for secure community micro-contributions.</p><div className="features"><Feature icon={<Target/>} title="Goal-driven" text="Every campaign has a clear funding target and timeline."/><Feature icon={<Heart/>} title="Community-powered" text="Backers contribute what they can."/><Feature icon={<ShieldCheck/>} title="Trust & safety" text="JWT authentication and role-based access."/><Feature icon={<Zap/>} title="Microservices architecture" text="Campaign, contribution and payment services communicate through a gateway."/><Feature icon={<Wallet/>} title="Mock payments" text="UPI, cards, net banking and wallet demo methods."/><Feature icon={<Sprout/>} title="From seed to scale" text="Ideas grow one micro-contribution at a time." /></div></main></Layout>}

function How(){return <Layout><main className="section narrow"><span className="pill"><Sprout/> How it works</span><h1>From idea to funded in five steps</h1>{["Create your account","Build your campaign","Launch your campaign","Receive contributions","Reach your goal"].map((x,i)=><div className="step" key={x}><b>STEP {i+1}</b><h3>{x}</h3></div>)}</main></Layout>}

function RequireAuth(){
  const location=useLocation();
  return base44.auth.isAuthenticated()&&currentUser()?<Outlet/>:<Navigate to="/login" replace state={{from:location}}/>;
}

export default function App(){
 return <Routes>
  <Route path="/" element={<Home/>}/><Route path="/login" element={<Login/>}/><Route path="/register" element={<Register/>}/><Route path="/load-balancer" element={<LoadBalancerDemo/>}/>
  <Route element={<RequireAuth/>}>
   <Route path="/explore" element={<Explore/>}/><Route path="/campaign/:id" element={<CampaignDetails/>}/><Route path="/create" element={<CreateCampaign/>}/>
   <Route path="/about" element={<About/>}/><Route path="/how-it-works" element={<How/>}/><Route path="*" element={<Navigate to="/" replace/>}/>
  </Route>
 </Routes>;
}
