import {BarChart,Bar,XAxis,YAxis,Tooltip,ResponsiveContainer} from 'recharts';
export default function Evaluation(){
 const data=[{name:'Relevance',v:0},{name:'Correctness',v:0},{name:'Faithfulness',v:0},{name:'Citation',v:0}];
 return <><header><div><p>Measured quality</p><h2>Evaluation Dashboard</h2></div><button className="button" onClick={()=>alert('Run POST /api/evaluation/run after a PDF and dataset are configured')}>Run evaluation</button></header><section className="panel"><h3>Metric overview</h3><div className="chart"><ResponsiveContainer width="100%" height={300}><BarChart data={data}><XAxis dataKey="name"/><YAxis domain={[0,1]}/><Tooltip/><Bar dataKey="v" fill="#6d5dfc" radius={[8,8,0,0]}/></BarChart></ResponsiveContainer></div></section></>
}
