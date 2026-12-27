import {useEffect,useState} from 'react';
import {api} from '../services/api';
import {Upload,Trash2,RefreshCw} from 'lucide-react';
export default function Documents(){
 const [docs,setDocs]=useState<any[]>([]);
 const load=()=>api.get('/api/documents').then(r=>setDocs(r.data));
 useEffect(()=>{load();const t=setInterval(load,3000);return()=>clearInterval(t)},[]);
 const upload=async(e:React.ChangeEvent<HTMLInputElement>)=>{if(e.target.files?.[0]){await api.post('/api/documents/upload',(()=>{const f=new FormData();f.append('file',e.target.files![0]);return f})(),{headers:{'Content-Type':'multipart/form-data'}});load()}};
 const remove=async(id:string)=>{await api.delete('/api/documents/'+id);load()};
 return <><header><div><p>Knowledge base</p><h2>Documents</h2></div><label className="button"><Upload size={16}/>Upload PDF<input type="file" accept=".pdf" hidden onChange={upload}/></label></header><section className="panel"><table><thead><tr><th>File</th><th>Pages</th><th>Status</th><th>Progress</th><th></th></tr></thead><tbody>{docs.map(d=><tr key={d.id}><td>{d.filename}</td><td>{d.totalPages||'—'}</td><td><span className="badge">{d.status}</span></td><td>{d.progress}%</td><td><button className="icon" onClick={()=>remove(d.id)}><Trash2 size={16}/></button></td></tr>)}</tbody></table></section></>
}
