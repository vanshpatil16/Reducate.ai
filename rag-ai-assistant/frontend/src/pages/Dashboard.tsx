import {useEffect,useState} from 'react';
import {api} from '../services/api';
export default function Dashboard(){
 const [docs,setDocs]=useState<any[]>([]);
 useEffect(()=>{api.get('/api/documents').then(r=>setDocs(r.data)).catch(()=>setDocs([]))},[]);
 const complete=docs.filter(d=>d.status==='COMPLETED').length;
 return <><header><div><p>Overview</p><h2>AI Document Intelligence</h2></div></header><section className="grid cards">
 {[['Documents',docs.length],['Processed',complete],['Questions','—'],['Avg Accuracy','—'],['Avg Latency','—'],['Hallucination','—']].map(([k,v])=><article key={k}><span>{k}</span><strong>{v}</strong></article>)}
 </section><section className="panel"><h3>Recent documents</h3>{docs.length?docs.slice(-5).reverse().map(d=><div className="row" key={d.id}><b>{d.filename}</b><span className={'badge '+d.status.toLower?.() }>{d.status}</span></div>):<p className="muted">Upload a PDF to begin.</p>}</section></>
}
