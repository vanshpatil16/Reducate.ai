import {useEffect,useState} from 'react';
import {api} from '../services/api';
export default function Chat(){
 const [docs,setDocs]=useState<any[]>([]),[documentId,setDocumentId]=useState(''),[question,setQuestion]=useState('');
 const [messages,setMessages]=useState<any[]>([]);
 useEffect(()=>{api.get('/api/documents').then(r=>{setDocs(r.data);if(r.data[0])setDocumentId(r.data[0].id)})},[]);
 const ask=async()=>{if(!documentId||!question.trim())return;setMessages(m=>[...m,{role:'user',text:question}]);const q=question;setQuestion('');
 try{const r=await api.post('/api/chat/ask',{documentId,question:q});setMessages(m=>[...m,{role:'assistant',text:r.data.answer,sources:r.data.sources,model:r.data.model}])}catch(e:any){setMessages(m=>[...m,{role:'assistant',text:e.response?.data?.error||'Request failed'}])}};
 return <><header><div><p>Grounded answers</p><h2>AI Chat Assistant</h2></div><select value={documentId} onChange={e=>setDocumentId(e.target.value)}>{docs.map(d=><option value={d.id} key={d.id}>{d.filename}</option>)}</select></header><section className="chat"><div className="messages">{messages.map((m,i)=><article className={m.role} key={i}><b>{m.role==='user'?'You':'Assistant'}</b><p>{m.text}</p>{m.sources?.length>0&&<div className="sources">{m.sources.map((s:any,j:number)=><button key={j} onClick={()=>window.open(`/api/documents/${documentId}/file#page=${s.page}`,'_blank')}>Page {s.page} · {s.document}</button>)}</div>}</article>)}</div><div className="composer"><input value={question} onChange={e=>setQuestion(e.target.value)} onKeyDown={e=>e.key==='Enter'&&ask()} placeholder="Ask about the uploaded document..."/><button onClick={ask}>Send</button></div></section></>
}
