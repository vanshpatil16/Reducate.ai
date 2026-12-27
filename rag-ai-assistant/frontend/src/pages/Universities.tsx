import {useEffect,useState} from 'react';
import {api} from '../services/api';
export default function Universities(){
 const [rows,setRows]=useState<any[]>([]);
 useEffect(()=>{api.get('/api/universities').then(r=>setRows(r.data)).catch(()=>setRows([]))},[]);
 return <><header><div><p>Data science analysis</p><h2>Private University Analytics</h2></div></header><section className="panel"><table><thead><tr><th>Rank</th><th>University</th><th>State</th><th>Score</th></tr></thead><tbody>{rows.map(r=><tr key={r.id||r.name}><td>{r.ranking||'—'}</td><td>{r.name}</td><td>{r.state}</td><td>{r.finalScore??'—'}</td></tr>)}</tbody></table>{rows.length===0&&<p className="muted">Run the Python university scoring module to populate evidence-backed rankings.</p>}</section></>
}
