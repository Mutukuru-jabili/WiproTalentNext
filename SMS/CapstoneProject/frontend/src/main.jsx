import {useState,useEffect} from 'react'
import {createRoot} from 'react-dom/client'
import axios from 'axios'
const P={auth:8081,students:8082,faculty:8083,departments:8084,courses:8084,enrollments:8084,attendance:8085,results:8086}
const api=(m,u,data)=>axios({method:m,url:`http://localhost:${P[u.split('/')[0]]}/api/${u}`,data,headers:sessionStorage.t?{Authorization:'Bearer '+sessionStorage.t}:{}}).then(r=>r.data)
const err=e=>alert(e.response?.data?.message||e.message)
const post=u=>v=>api('post',u,v)
function F({t,f,go}){
 const [v,set]=useState({})
 return <form onSubmit={e=>{e.preventDefault();go(v).then(()=>alert('Done')).catch(err)}}><h3>{t}</h3>{f.split(' ').map(k=><input key={k} placeholder={k} type={k=='password'?k:k.endsWith('Date')?'date':'text'} onChange={e=>set({...v,[k]:e.target.value||null})}/>)}<button>Submit</button></form>
}
function T({t,u}){
 const [r,set]=useState([])
 const load=()=>api('get',u).then(d=>set([].concat(d))).catch(err)
 useEffect(()=>{load()},[u])
 return <div><h3>{t} <button onClick={load}>Refresh</button></h3><table><tbody>{r[0]&&<tr>{Object.keys(r[0]).map(k=><th key={k}>{k}</th>)}</tr>}{r.map((x,i)=><tr key={i}>{Object.values(x).map((y,j)=><td key={j}>{y??'N/A'}</td>)}</tr>)}</tbody></table></div>
}
function Report(){
 const [d,set]=useState()
 const [s,setS]=useState('')
 const load=()=>api('get','auth/me').then(m=>Promise.all([api('get','students/user/'+m.id),api('get','courses'),api('get','departments'),api('get','enrollments/mine'),api('get','results/mine')])).then(set).catch(err)
 useEffect(()=>{load()},[])
 if(!d)return null
 const [p,c,dp,en,rs]=d
 const sem=s||p.semester
 const rows=en.map(e=>c.find(x=>x.id==e.courseId)).filter(x=>x.semester==sem).map(x=>({...x,r:rs.find(y=>y.courseId==x.id)}))
 const full=rows.length&&rows.every(x=>x.r?.totalMarks!=null)
 return <div><h3>Performance Report <button onClick={load}>Refresh</button></h3><input placeholder="semester" onChange={e=>setS(e.target.value)}/><p>{p.name} | {p.rollNumber} | {dp.find(x=>x.id==p.departmentId)?.departmentName} | Semester {sem}</p><table><tbody><tr>{['Code','Course','Internal','External','Total','Grade','Status'].map(h=><th key={h}>{h}</th>)}</tr>{rows.map(x=><tr key={x.id}>{[x.courseCode,x.courseName,x.r?.internalMarks,x.r?.externalMarks,x.r?.totalMarks,x.r?.grade,x.r?.resultStatus].map((y,i)=><td key={i}>{y??'-'}</td>)}</tr>)}</tbody></table><p>{full?`Overall ${(rows.reduce((a,x)=>a+x.r.totalMarks,0)/rows.length).toFixed(2)}% | Passed ${rows.filter(x=>x.r.resultStatus=='PASS').length} | Failed ${rows.filter(x=>x.r.resultStatus=='FAIL').length}`:'Report incomplete'}</p></div>
}
function Faculty({id}){
 const [c,set]=useState([])
 const [s,setS]=useState('')
 useEffect(()=>{Promise.all([api('get','faculty/user/'+id),api('get','courses')]).then(([f,l])=>set(l.filter(x=>x.facultyId==f.id))).catch(err)},[])
 return <><h3>Assigned Courses</h3><select onChange={e=>setS(e.target.value)}><option value="">Select course</option>{c.map(x=><option key={x.id} value={x.id}>{x.courseName}</option>)}</select>{s&&<div key={s}><T t="Enrolled Students" u={`courses/${s}/students`}/><F t="Attendance (PRESENT/ABSENT)" f="studentId attendanceDate status" go={v=>api('post','attendance',{...v,courseId:s})}/><F t="Marks" f="studentId semester internalMarks externalMarks" go={v=>api('post','results',{...v,courseId:s})}/></div>}</>
}
const Admin=()=><><F t="Department" f="departmentCode departmentName" go={post('departments')}/><T t="Departments" u="departments"/><F t="Faculty" f="name email password facultyCode departmentId designation" go={post('auth/faculty')}/><T t="Faculty" u="faculty"/><F t="Course" f="courseCode courseName departmentId facultyId semester credits" go={post('courses')}/><T t="Courses" u="courses"/><F t="Student Academic Details" f="id rollNumber departmentId semester" go={v=>api('put','students/'+v.id,v)}/><T t="Students" u="students"/><T t="Enrollments" u="enrollments"/><T t="Attendance" u="attendance"/><T t="Results" u="results"/></>
const Student=({id})=><><T t="My Profile" u={'students/user/'+id}/><F t="Update Profile" f="phone gender address" go={v=>api('put','students/me',v)}/><T t="Available Courses" u="courses"/><F t="Enroll" f="courseId" go={v=>api('post','enrollments',v)}/><T t="My Courses" u="enrollments/mine"/><T t="My Attendance" u="attendance/mine"/><T t="My Results" u="results/mine"/><Report/></>
function App(){
 const [u,set]=useState(JSON.parse(sessionStorage.u||'null'))
 if(!u)return <main><h1>Student Management System</h1><F t="Login" f="email password" go={v=>api('post','auth/login',v).then(d=>{sessionStorage.t=d.token;sessionStorage.u=JSON.stringify(d);set(d)})}/><F t="Student Registration" f="name email password" go={post('auth/register')}/></main>
 return <main><h1>{u.name} ({u.role})</h1><button onClick={()=>{sessionStorage.clear();set(null)}}>Logout</button>{u.role=='ADMIN'?<Admin/>:u.role=='FACULTY'?<Faculty id={u.id}/>:<Student id={u.id}/>}</main>
}
const st=document.createElement('style')
st.textContent='body{font-family:Arial;background:#eef4ff;margin:0}main{max-width:900px;margin:auto;padding:16px;overflow-x:auto}h1,h3{color:#1d4ed8}input,select,button{margin:4px;padding:8px}button{background:#1d4ed8;color:#fff;border:0}table{width:100%;background:#fff;border-collapse:collapse}td,th{border:1px solid #bfdbfe;padding:6px}'
document.head.append(st)
createRoot(document.getElementById('root')).render(<App/>)
