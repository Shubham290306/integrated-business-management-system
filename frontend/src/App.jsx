import { useCallback, useEffect, useState } from 'react'
import { api } from './api'
import { Clients, CrmDashboard, Followups, Leads } from './components/CrmModule'
import { CreditCardApplications, FinanceDashboard, LoanApplications } from './components/FinanceModule'
import './App.css'

const emptyJob = {
  title: '',
  description: '',
  qualification: '',
  requiredExperience: '',
  salaryMin: '',
  salaryMax: '',
  location: '',
  status: 'OPEN',
}

const emptyCandidate = {
  fullName: '',
  email: '',
  phone: '',
  qualification: '',
  experienceYears: '0',
  skillsText: '',
}

function App() {
  const [page, setPage] = useState('dashboard')
  const [error, setError] = useState('')

  const recruitmentNav = [
    ['dashboard', 'Dashboard'],
    ['jobs', 'Jobs'],
    ['candidates', 'Candidates'],
    ['interviews', 'Interviews'],
  ]

  const crmNav = [
    ['crm-dashboard', 'CRM Dashboard'],
    ['crm-clients', 'Clients'],
    ['crm-leads', 'Leads'],
    ['crm-followups', 'Follow-ups'],
  ]

  const financeNav = [
    ['finance-dashboard', 'Finance Dashboard'],
    ['finance-cards', 'Credit Cards'],
    ['finance-loans', 'Loans'],
  ]

  const allNav = [...recruitmentNav, ...crmNav, ...financeNav]
  const isCrm = page.startsWith('crm-')
  const isFinance = page.startsWith('finance-')

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">IBMS</div>
        <nav>
          <span className="nav-label">Recruitment</span>
          {recruitmentNav.map(([key, label]) => (
            <button className={page === key ? 'active' : ''} key={key} onClick={() => setPage(key)}>
              {label}
            </button>
          ))}
          <span className="nav-label">Business / CRM</span>
          {crmNav.map(([key, label]) => (
            <button className={page === key ? 'active' : ''} key={key} onClick={() => setPage(key)}>
              {label}
            </button>
          ))}
          <span className="nav-label">Financial Services</span>
          {financeNav.map(([key, label]) => (
            <button className={page === key ? 'active' : ''} key={key} onClick={() => setPage(key)}>
              {label}
            </button>
          ))}
        </nav>
      </aside>
      <main>
        <header className="topbar">
          <div>
            <span className="eyebrow">
              {isFinance ? 'Financial Services Management' : isCrm ? 'Business / CRM Management' : 'Recruitment Management'}
            </span>
            <h1>{allNav.find(([key]) => key === page)?.[1] || 'IBMS'}</h1>
          </div>
        </header>
        {error && <div className="alert error" onClick={() => setError('')}>{error}</div>}
        {page === 'dashboard' && <Dashboard setError={setError} />}
        {page === 'jobs' && <Jobs setError={setError} />}
        {page === 'candidates' && <Candidates setError={setError} />}
        {page === 'interviews' && <Interviews setError={setError} />}
        {page === 'crm-dashboard' && <CrmDashboard setError={setError} />}
        {page === 'crm-clients' && <Clients setError={setError} />}
        {page === 'crm-leads' && <Leads setError={setError} />}
        {page === 'crm-followups' && <Followups setError={setError} />}
        {page === 'finance-dashboard' && <FinanceDashboard setError={setError} />}
        {page === 'finance-cards' && <CreditCardApplications setError={setError} />}
        {page === 'finance-loans' && <LoanApplications setError={setError} />}
      </main>
    </div>
  )
}

function Dashboard({ setError }) {
  const [data, setData] = useState(null)

  const load = useCallback(
    () => api.dashboard().then(setData).catch((e) => setError(e.message)),
    [setError],
  )
  useEffect(() => { load() }, [load])

  if (!data) return <Loading />

  const cards = [
    ['Total Jobs', data.totalJobs],
    ['Total Candidates', data.totalCandidates],
    ['Scheduled Interviews', data.interviewsScheduled],
    ['Selected Candidates', data.selectedCandidates],
    ['Pending Applications', data.pendingApplications],
  ]

  return (
    <>
      <section className="metric-grid">
        {cards.map(([label, value]) => (
          <div className="metric-card" key={label}>
            <span>{label}</span>
            <strong>{value}</strong>
          </div>
        ))}
      </section>
      <section className="panel">
        <div className="panel-heading"><h2>Upcoming Interviews</h2></div>
        <DataTable
          columns={['Candidate', 'Job', 'Date', 'Time', 'Interviewer', 'Status']}
          rows={data.upcomingInterviews.map((item) => [
            item.candidateName,
            item.jobTitle,
            item.interviewDate,
            item.interviewTime,
            item.interviewerName,
            item.interviewResult,
          ])}
          empty="No upcoming interviews"
        />
      </section>
    </>
  )
}

function Jobs({ setError }) {
  const [jobs, setJobs] = useState([])
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('')
  const [editing, setEditing] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState(emptyJob)

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (search) params.set('keyword', search)
    if (status) params.set('status', status)
    api.jobs.list(params.size ? `?${params}` : '')
      .then(setJobs)
      .catch((e) => setError(e.message))
  }, [search, status, setError])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyJob)
    setShowForm(true)
  }

  const openEdit = (job) => {
    setEditing(job.id)
    setForm({
      title: job.title,
      description: job.description || '',
      qualification: job.qualification || '',
      requiredExperience: job.requiredExperience || '',
      salaryMin: job.salaryMin ?? '',
      salaryMax: job.salaryMax ?? '',
      location: job.location || '',
      status: job.status,
    })
    setShowForm(true)
  }

  const submit = async (event) => {
    event.preventDefault()
    const payload = {
      ...form,
      salaryMin: form.salaryMin === '' ? null : Number(form.salaryMin),
      salaryMax: form.salaryMax === '' ? null : Number(form.salaryMax),
    }
    try {
      if (editing) await api.jobs.update(editing, payload)
      else await api.jobs.create(payload)
      setShowForm(false)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const changeStatus = async (job, nextStatus) => {
    try {
      await api.jobs.updateStatus(job.id, nextStatus)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const remove = async (job) => {
    if (!window.confirm(`Delete ${job.title}?`)) return
    try {
      await api.jobs.remove(job.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="toolbar">
          <input placeholder="Search jobs..." value={search} onChange={(e) => setSearch(e.target.value)} />
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">All statuses</option>
            <option>OPEN</option>
            <option>CLOSED</option>
          </select>
        </div>
        <button className="primary" onClick={openCreate}>+ Add Job</button>
      </div>
      <DataTable
        columns={['Job', 'Qualification', 'Experience', 'Salary', 'Location', 'Status', 'Actions']}
        rows={jobs.map((job) => [
          job.title,
          job.qualification || '-',
          job.requiredExperience || '-',
          formatSalary(job.salaryMin, job.salaryMax),
          job.location || '-',
          <Status key="status" value={job.status} />,
          <div className="actions" key="actions">
            <button onClick={() => openEdit(job)}>Edit</button>
            <button onClick={() => changeStatus(job, job.status === 'OPEN' ? 'CLOSED' : 'OPEN')}>
              {job.status === 'OPEN' ? 'Close' : 'Open'}
            </button>
            <button className="danger" onClick={() => remove(job)}>Delete</button>
          </div>,
        ])}
        empty="No jobs found"
      />
      {showForm && (
        <Modal title={editing ? 'Edit Job' : 'Add Job'} onClose={() => setShowForm(false)}>
          <form className="form-grid" onSubmit={submit}>
            <Field label="Job title" required><input required value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} /></Field>
            <Field label="Qualification"><input value={form.qualification} onChange={(e) => setForm({ ...form, qualification: e.target.value })} /></Field>
            <Field label="Experience"><input value={form.requiredExperience} onChange={(e) => setForm({ ...form, requiredExperience: e.target.value })} /></Field>
            <Field label="Location"><input value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} /></Field>
            <Field label="Minimum salary"><input type="number" min="0" value={form.salaryMin} onChange={(e) => setForm({ ...form, salaryMin: e.target.value })} /></Field>
            <Field label="Maximum salary"><input type="number" min="0" value={form.salaryMax} onChange={(e) => setForm({ ...form, salaryMax: e.target.value })} /></Field>
            <Field label="Status"><select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}><option>OPEN</option><option>CLOSED</option></select></Field>
            <Field label="Description" className="full"><textarea rows="4" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></Field>
            <div className="form-actions full"><button type="button" onClick={() => setShowForm(false)}>Cancel</button><button className="primary" type="submit">Save Job</button></div>
          </form>
        </Modal>
      )}
    </section>
  )
}

function Candidates({ setError }) {
  const [candidates, setCandidates] = useState([])
  const [filters, setFilters] = useState({ keyword: '', qualification: '', skill: '', minExperience: '', maxExperience: '' })
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing] = useState(null)
  const [detail, setDetail] = useState(null)
  const [form, setForm] = useState(emptyCandidate)
  const [formErrors, setFormErrors] = useState({})
  const [resumeFile, setResumeFile] = useState(null)

  const load = useCallback(() => {
    const params = new URLSearchParams()
    Object.entries(filters).forEach(([key, value]) => { if (value !== '') params.set(key, value) })
    api.candidates.list(params.size ? `?${params}` : '')
      .then(setCandidates)
      .catch((e) => setError(e.message))
  }, [filters, setError])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyCandidate)
    setResumeFile(null)
    setFormErrors({})
    setShowForm(true)
  }

  const openEdit = (candidate) => {
    setEditing(candidate.id)
    setForm({
      fullName: candidate.fullName,
      email: candidate.email,
      phone: candidate.phone || '',
      qualification: candidate.qualification || '',
      experienceYears: candidate.experienceYears,
      skillsText: (candidate.skills || []).join(', '),
    })
    setResumeFile(null)
    setFormErrors({})
    setShowForm(true)
  }

  const validateCandidate = (values) => {
    const errors = {}
    const name = values.fullName.trim()
    const email = values.email.trim()
    const phone = values.phone.trim()

    if (!name) {
      errors.fullName = 'Full name is required'
    } else if (/^[^A-Za-z]/.test(name)) {
      errors.fullName = 'Name cannot start with a number or special character'
    } else if (name.length > 100) {
      errors.fullName = 'Full name must be at most 100 characters'
    }

    if (!email) {
      errors.email = 'Email is required'
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
      errors.email = 'Enter a valid email address'
    } else if (email.length > 120) {
      errors.email = 'Email must be at most 120 characters'
    }

    if (phone && !/^\d{10}$/.test(phone)) {
      errors.phone = 'Phone number must be exactly 10 digits'
    }

    if (values.qualification.length > 150) {
      errors.qualification = 'Qualification must be at most 150 characters'
    }

    const exp = Number(values.experienceYears)
    if (values.experienceYears === '' || Number.isNaN(exp)) {
      errors.experienceYears = 'Experience years is required'
    } else if (exp < 0) {
      errors.experienceYears = 'Experience cannot be negative'
    } else if (exp > 60) {
      errors.experienceYears = 'Experience cannot exceed 60 years'
    }

    if (resumeFile) {
      const ext = resumeFile.name.split('.').pop()?.toLowerCase() || ''
      if (!['pdf', 'doc', 'docx', 'jpg', 'jpeg'].includes(ext)) {
        errors.resume = 'Only PDF, DOC, DOCX, JPG, and JPEG files are allowed'
      } else if (resumeFile.size > 5 * 1024 * 1024) {
        errors.resume = 'Resume file must be 5 MB or smaller'
      }
    }

    return errors
  }

  const updateField = (field, value) => {
    const next = { ...form, [field]: value }
    setForm(next)
    if (formErrors[field]) {
      const nextErrors = validateCandidate(next)
      setFormErrors((prev) => ({ ...prev, [field]: nextErrors[field] }))
    }
  }

  const submit = async (event) => {
    event.preventDefault()
    const errors = validateCandidate(form)
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors)
      return
    }
    const skills = [...new Set(
      form.skillsText.split(',').map((skill) => skill.trim()).filter(Boolean),
    )]
    const payload = {
      fullName: form.fullName.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      qualification: form.qualification.trim(),
      experienceYears: Number(form.experienceYears),
      skills,
    }
    try {
      const saved = editing
        ? await api.candidates.update(editing, payload)
        : await api.candidates.create(payload)
      if (resumeFile) {
        await api.candidates.uploadResume(saved.id, resumeFile)
      }
      setResumeFile(null)
      setFormErrors({})
      setShowForm(false)
      load()
    } catch (e) {
      if (e.fieldErrors) setFormErrors(e.fieldErrors)
      else setError(e.message)
    }
  }

  const remove = async (candidate) => {
    if (!window.confirm(`Delete ${candidate.fullName}?`)) return
    try {
      await api.candidates.remove(candidate.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const openDetail = (id) => api.candidates.get(id).then(setDetail).catch((e) => setError(e.message))

  const uploadResume = async (candidateId, file) => {
    try {
      await api.candidates.uploadResume(candidateId, file)
      load()
      if (detail?.candidate.id === candidateId) openDetail(candidateId)
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="toolbar candidate-toolbar">
          <input placeholder="Search name, email, skill..." value={filters.keyword} onChange={(e) => setFilters({ ...filters, keyword: e.target.value })} />
          <input placeholder="Qualification" value={filters.qualification} onChange={(e) => setFilters({ ...filters, qualification: e.target.value })} />
          <input placeholder="Skill" value={filters.skill} onChange={(e) => setFilters({ ...filters, skill: e.target.value })} />
          <input type="number" min="0" placeholder="Min years" value={filters.minExperience} onChange={(e) => setFilters({ ...filters, minExperience: e.target.value })} />
          <input type="number" min="0" placeholder="Max years" value={filters.maxExperience} onChange={(e) => setFilters({ ...filters, maxExperience: e.target.value })} />
        </div>
        <button className="primary" onClick={openCreate}>+ Add Candidate</button>
      </div>
      <DataTable
        columns={['Candidate', 'Qualification', 'Experience', 'Skills', 'Resume', 'Actions']}
        rows={candidates.map((candidate) => [
          <><strong>{candidate.fullName}</strong><small>{candidate.email}</small></>,
          candidate.qualification || '-',
          `${candidate.experienceYears} years`,
          candidate.skills.join(', ') || '-',
          candidate.hasResume ? (
            <span className="resume-cell">
              Available{' '}
              <a
                className="resume-view-link"
                href={`/api/candidates/${candidate.id}/resume?inline=true`}
                target="_blank"
                rel="noreferrer"
              >
                View
              </a>
            </span>
          ) : 'Not uploaded',
          <div className="actions" key="actions">
            <button onClick={() => openDetail(candidate.id)}>View</button>
            <button onClick={() => openEdit(candidate)}>Edit</button>
            <button className="danger" onClick={() => remove(candidate)}>Delete</button>
          </div>,
        ])}
        empty="No candidates found"
      />
      {showForm && (
        <Modal title={editing ? 'Edit Candidate' : 'Add Candidate'} onClose={() => setShowForm(false)}>
          <form className="form-grid" onSubmit={submit} noValidate>
            <Field label="Full name" required error={formErrors.fullName}><input value={form.fullName} onChange={(e) => updateField('fullName', e.target.value)} /></Field>
            <Field label="Email" required error={formErrors.email}><input type="email" value={form.email} onChange={(e) => updateField('email', e.target.value)} /></Field>
            <Field label="Phone" error={formErrors.phone}><input value={form.phone} onChange={(e) => updateField('phone', e.target.value)} /></Field>
            <Field label="Qualification" error={formErrors.qualification}><input value={form.qualification} onChange={(e) => updateField('qualification', e.target.value)} /></Field>
            <Field label="Experience years" required error={formErrors.experienceYears}><input type="number" min="0" max="60" step="0.1" value={form.experienceYears} onChange={(e) => updateField('experienceYears', e.target.value)} /></Field>
            <Field label="Skills"><input placeholder="e.g. Java, Spring Boot, React" value={form.skillsText} onChange={(e) => updateField('skillsText', e.target.value)} /><small>Separate skills with commas</small></Field>
            <Field label="Resume (PDF, DOC, DOCX, JPG, JPEG)" className="full" error={formErrors.resume}>
              <input
                type="file"
                accept=".pdf,.doc,.docx,.jpg,.jpeg"
                onChange={(e) => {
                  const file = e.target.files[0] || null
                  setResumeFile(file)
                  setFormErrors((prev) => ({ ...prev, resume: undefined }))
                }}
              />
              <small>Optional, max 5 MB</small>
            </Field>
            <div className="form-actions full"><button type="button" onClick={() => setShowForm(false)}>Cancel</button><button className="primary" type="submit">Save Candidate</button></div>
          </form>
        </Modal>
      )}
      {detail && (
        <Modal title="Candidate Details" onClose={() => setDetail(null)}>
          <div className="detail-grid">
            <div><span>Full name</span><strong>{detail.candidate.fullName}</strong></div>
            <div><span>Email</span><strong>{detail.candidate.email}</strong></div>
            <div><span>Phone</span><strong>{detail.candidate.phone || '-'}</strong></div>
            <div><span>Qualification</span><strong>{detail.candidate.qualification || '-'}</strong></div>
            <div><span>Experience</span><strong>{detail.candidate.experienceYears} years</strong></div>
            <div><span>Skills</span><strong>{detail.candidate.skills.join(', ') || '-'}</strong></div>
          </div>
          <div className="resume-box">
            <strong>Resume</strong>
            {detail.candidate.hasResume ? (
              <>
                <a href={`/api/candidates/${detail.candidate.id}/resume?inline=true`} target="_blank" rel="noreferrer">View Resume</a>
                <a href={`/api/candidates/${detail.candidate.id}/resume`} target="_blank" rel="noreferrer">Download</a>
              </>
            ) : <span>Not uploaded</span>}
            <input type="file" accept=".pdf,.doc,.docx,.jpg,.jpeg" onChange={(e) => e.target.files[0] && uploadResume(detail.candidate.id, e.target.files[0])} />
          </div>
          {detail.interviews.length > 0 && (
            <DataTable columns={['Job', 'Date', 'Time', 'Interviewer', 'Result']} rows={detail.interviews.map((item) => [item.jobTitle, item.interviewDate, item.interviewTime, item.interviewerName, item.interviewResult])} />
          )}
        </Modal>
      )}
    </section>
  )
}

function Interviews({ setError }) {
  const [interviews, setInterviews] = useState([])
  const [candidates, setCandidates] = useState([])
  const [jobs, setJobs] = useState([])
  const [filters, setFilters] = useState({ keyword: '', result: '' })
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ candidateId: '', jobId: '', interviewDate: '', interviewTime: '', interviewerName: '', interviewerContact: '', remarks: '' })
  const [formErrors, setFormErrors] = useState({})

  const getTodayDate = () => {
    const now = new Date()
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  const validateInterview = (values) => {
    const errors = {}
    const interviewerName = values.interviewerName.trim()
    const interviewerContact = values.interviewerContact.trim()

    if (!values.candidateId) {
      errors.candidateId = 'Please select a candidate'
    }
    if (!values.jobId) {
      errors.jobId = 'Please select a job'
    }
    if (!values.interviewDate) {
      errors.interviewDate = 'Interview date is required'
    } else if (values.interviewDate < getTodayDate()) {
      errors.interviewDate = 'Interview date cannot be in the past'
    }
    if (!values.interviewTime) {
      errors.interviewTime = 'Interview time is required'
    }
    if (!interviewerName) {
      errors.interviewerName = 'Interviewer name is required'
    } else if (/^[^A-Za-z]/.test(interviewerName)) {
      errors.interviewerName = 'Interviewer name cannot start with a number or special character'
    } else if (interviewerName.length > 100) {
      errors.interviewerName = 'Interviewer name must be at most 100 characters'
    }
    if (interviewerContact && !/^\d{10}$/.test(interviewerContact)) {
      errors.interviewerContact = 'Phone number must be exactly 10 digits'
    }
    if (values.remarks.length > 255) {
      errors.remarks = 'Remarks must be at most 255 characters'
    }
    return errors
  }

  const updateField = (field, value) => {
    const next = { ...form, [field]: value }
    setForm(next)
    if (formErrors[field]) {
      const nextErrors = validateInterview(next)
      setFormErrors((prev) => ({ ...prev, [field]: nextErrors[field] }))
    }
  }

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (filters.keyword) params.set('keyword', filters.keyword)
    if (filters.result) params.set('result', filters.result)
    api.interviews.list(params.size ? `?${params}` : '').then(setInterviews).catch((e) => setError(e.message))
  }, [filters, setError])

  useEffect(() => { load() }, [load])
  useEffect(() => {
    api.candidates.list().then(setCandidates).catch((e) => setError(e.message))
    api.jobs.list().then(setJobs).catch((e) => setError(e.message))
  }, [setError])

  const submit = async (event) => {
    event.preventDefault()
    const errors = validateInterview(form)
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors)
      return
    }
    try {
      await api.interviews.schedule({
        candidateId: Number(form.candidateId),
        jobId: Number(form.jobId),
        interviewDate: form.interviewDate,
        interviewTime: form.interviewTime,
        interviewerName: form.interviewerName.trim(),
        interviewerContact: form.interviewerContact.trim(),
        remarks: form.remarks.trim(),
      })
      setShowForm(false)
      setFormErrors({})
      setForm({ candidateId: '', jobId: '', interviewDate: '', interviewTime: '', interviewerName: '', interviewerContact: '', remarks: '' })
      load()
    } catch (e) {
      if (e.fieldErrors) setFormErrors(e.fieldErrors)
      else setError(e.message)
    }
  }

  const updateResult = async (interview, result) => {
    try {
      await api.interviews.updateResult(interview.id, { interviewResult: result })
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="toolbar">
          <input placeholder="Search candidate or job..." value={filters.keyword} onChange={(e) => setFilters({ ...filters, keyword: e.target.value })} />
          <select value={filters.result} onChange={(e) => setFilters({ ...filters, result: e.target.value })}>
            <option value="">All results</option><option>PENDING</option><option>SELECTED</option><option>REJECTED</option><option>ON_HOLD</option>
          </select>
        </div>
        <button className="primary" onClick={() => { setFormErrors({}); setShowForm(true) }}>+ Schedule Interview</button>
      </div>
      <DataTable
        columns={['Candidate', 'Job', 'Date', 'Time', 'Interviewer', 'Status', 'Result', 'Actions']}
        rows={interviews.map((item) => [
          item.candidateName,
          item.jobTitle,
          item.interviewDate,
          item.interviewTime,
          item.interviewerName,
          <Status key="status" value={item.interviewStatus} />,
          <Status key="result" value={item.interviewResult} />,
          <div className="actions" key="actions">
            {item.interviewResult === 'PENDING' ? (
              <>
                <button onClick={() => updateResult(item, 'SELECTED')}>Select</button>
                <button onClick={() => updateResult(item, 'ON_HOLD')}>Hold</button>
                <button className="danger" onClick={() => updateResult(item, 'REJECTED')}>Reject</button>
              </>
            ) : <span>-</span>}
          </div>,
        ])}
        empty="No interviews found"
      />
      {showForm && (
        <Modal title="Schedule Interview" onClose={() => setShowForm(false)}>
          <form className="form-grid" onSubmit={submit} noValidate>
            <Field label="Candidate" required error={formErrors.candidateId}><select value={form.candidateId} onChange={(e) => updateField('candidateId', e.target.value)}><option value="">Select candidate</option>{candidates.map((item) => <option value={item.id} key={item.id}>{item.fullName}</option>)}</select></Field>
            <Field label="Job" required error={formErrors.jobId}><select value={form.jobId} onChange={(e) => updateField('jobId', e.target.value)}><option value="">Select job</option>{jobs.filter((item) => item.status === 'OPEN').map((item) => <option value={item.id} key={item.id}>{item.title}</option>)}</select></Field>
            <Field label="Interview date" required error={formErrors.interviewDate}><input type="date" min={getTodayDate()} value={form.interviewDate} onChange={(e) => updateField('interviewDate', e.target.value)} /></Field>
            <Field label="Interview time" required error={formErrors.interviewTime}><input type="time" value={form.interviewTime} onChange={(e) => updateField('interviewTime', e.target.value)} /></Field>
            <Field label="Interviewer name" required error={formErrors.interviewerName}><input value={form.interviewerName} onChange={(e) => updateField('interviewerName', e.target.value)} /></Field>
            <Field label="Interviewer contact" error={formErrors.interviewerContact}><input value={form.interviewerContact} onChange={(e) => updateField('interviewerContact', e.target.value)} /></Field>
            <Field label="Remarks" className="full" error={formErrors.remarks}><textarea rows="3" value={form.remarks} onChange={(e) => updateField('remarks', e.target.value)} /></Field>
            <div className="form-actions full"><button type="button" onClick={() => setShowForm(false)}>Cancel</button><button className="primary" type="submit">Schedule</button></div>
          </form>
        </Modal>
      )}
    </section>
  )
}

function DataTable({ columns, rows, empty }) {
  return (
    <div className="table-wrap">
      <table>
        <thead><tr>{columns.map((column) => <th key={column}>{column}</th>)}</tr></thead>
        <tbody>
          {rows.length === 0 ? (
            <tr><td className="empty" colSpan={columns.length}>{empty}</td></tr>
          ) : rows.map((row, rowIndex) => (
            <tr key={rowIndex}>{row.map((cell, cellIndex) => <td key={cellIndex}>{cell}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function Field({ label, required, error, className = '', children }) {
  return (
    <label className={`field ${error ? 'has-error' : ''} ${className}`}>
      <span>{label}{required ? ' *' : ''}</span>
      {children}
      {error && <small className="field-error">{error}</small>}
    </label>
  )
}

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-heading"><h2>{title}</h2><button type="button" onClick={onClose}>×</button></div>
        {children}
      </div>
    </div>
  )
}

function Status({ value }) {
  return <span className={`status ${value.toLowerCase()}`}>{value.replaceAll('_', ' ')}</span>
}

function Loading() {
  return <div className="loading">Loading recruitment data...</div>
}

function formatSalary(min, max) {
  if (!min && !max) return '-'
  const format = (value) => value ? Number(value).toLocaleString('en-IN') : '-'
  return `${format(min)} - ${format(max)}`
}

export default App
