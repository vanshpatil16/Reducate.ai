import {Routes,Route} from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import Documents from './pages/Documents';
import Chat from './pages/Chat';
import Evaluation from './pages/Evaluation';
import Comparison from './pages/Comparison';
import Universities from './pages/Universities';
export default function App(){return <Routes><Route path="/" element={<Dashboard/>}/><Route path="/documents" element={<Documents/>}/><Route path="/chat" element={<Chat/>}/><Route path="/evaluation" element={<Evaluation/>}/><Route path="/comparison" element={<Comparison/>}/><Route path="/universities" element={<Universities/>}/></Routes>}
