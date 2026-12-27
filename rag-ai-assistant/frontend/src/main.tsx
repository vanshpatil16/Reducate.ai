import React from 'react';
import ReactDOM from 'react-dom/client';
import {BrowserRouter,NavLink,Route,Routes} from 'react-router-dom';
import {FileText,LayoutDashboard,MessageSquareText,ChartNoAxesCombined,Scale,GraduationCap} from 'lucide-react';
import App from './App';
import './styles.css';

const icons={Dashboard:LayoutDashboard,Documents:FileText,Chat:MessageSquareText,Evaluation:ChartNoAxesCombined,Comparison:Scale,Universities:GraduationCap};
function Layout(){
 return <div className="shell"><aside><h1>Reducate<span>.ai</span></h1><nav>{Object.entries(icons).map(([label,Icon])=><NavLink key={label} to={label==='Dashboard'?'/':`/${label.toLowerCase()}`}><Icon size={18}/>{label}</NavLink>)}</nav></aside><main><App/></main></div>
}
ReactDOM.createRoot(document.getElementById('root')!).render(<React.StrictMode><BrowserRouter><Layout/></BrowserRouter></React.StrictMode>);
