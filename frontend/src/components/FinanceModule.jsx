import { useCallback, useEffect, useState } from 'react'
import { api } from '../api'

const EMPLOYMENT_TYPES = ['SALARIED', 'SELF_EMPLOYED', 'BUSINESS', 'OTHER']

const CREDIT_CARD_STATUSES = [
  'NEW',
  'DOCUMENTS_PENDING',
  'SUBMITTED',
  'UNDER_PROCESS',
  'APPROVED',
  'REJECTED',
  'CLOSED',
]

const LOAN_TYPES = ['PERSONAL', 'BUSINESS', 'VEHICLE', 'OTHER']

const LOAN_STATUSES = [
  'NEW_ENQUIRY',
  'DOCUMENTS_PENDING',
  'APPLICATION_SUBMITTED',
  'UNDER_PROCESS',
  'APPROVED',
  'REJECTED',
  'CLOSED',
]

const DOCUMENT_TYPES = ['ID_PROOF', 'ADDRESS_PROOF', 'INCOME_PROOF', 'OTHER']

const emptyCreditCard = {
  customerName: '',
  mobile: '',
  email: '',
  employmentType: 'SALARIED',
  monthlyIncome: '',
  city: '',
  requiredCard: '',
  status: 'NEW',
}

const emptyLoan = {
  customerName: '',
  mobile: '',
  email: '',
  loanType: 'PERSONAL',
  employmentType: 'SALARIED',
  monthlyIncome: '',
  loanAmount: '',
  purpose: '',
  city: '',
  status: 'NEW_ENQUIRY',
}

function formatCurrency(val) {
  if (val === null || val === undefined || val === '') return '-'
  const num = Number(val)
  if (Number.isNaN(num)) return '-'
  return `₹${num.toLocaleString('en-IN')}`
}

export function FinanceDashboard({ setError }) {
  const [data, setData] = useState(null)

  const load = useCallback(
    () => api.finance.dashboard().then(setData).catch((e) => setError(e.message)),
    [setError],
  )
  useEffect(() => { load() }, [load])

  if (!data) return <div className="loading">Loading Finance dashboard...</div>

  const cards = [
    ['Credit Card Applications', data.totalCreditCardApplications],
    ['Loan Applications', data.totalLoanApplications],
    ['Credit Cards (Docs Pending)', data.creditCardsDocumentsPending],
    ['Loans (Docs Pending)', data.loansDocumentsPending],
    ['Total Docs Pending', data.totalApplicationsWithDocumentsPending],
  ]

  return (
    <>
      <div className="notice-banner">
        Tracking only: Statuses record manual updates and bank/institution decisions. This module does not assess eligibility, verify KYC, or make credit decisions.
      </div>

      <section className="metric-grid">
        {cards.map(([label, value]) => (
          <div className="metric-card" key={label}>
            <span>{label}</span>
            <strong>{value}</strong>
          </div>
        ))}
      </section>

      <section className="panel">
        <div className="panel-heading"><h2>Credit Card Applications by Status</h2></div>
        <div className="detail-grid" style={{ padding: '16px 18px', marginBottom: 0 }}>
          {CREDIT_CARD_STATUSES.map((st) => (
            <div key={st}>
              <span>{st.replaceAll('_', ' ')}</span>
              <strong>{data.creditCardsByStatus?.[st] ?? 0}</strong>
            </div>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading"><h2>Loan Applications by Status</h2></div>
        <div className="detail-grid" style={{ padding: '16px 18px', marginBottom: 0 }}>
          {LOAN_STATUSES.map((st) => (
            <div key={st}>
              <span>{st.replaceAll('_', ' ')}</span>
              <strong>{data.loansByStatus?.[st] ?? 0}</strong>
            </div>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading"><h2>Recent Credit Card Applications</h2></div>
        <DataTable
          columns={['Customer', 'Mobile', 'Employment', 'Required Card', 'Docs', 'Status']}
          rows={data.recentCreditCardApplications.map((item) => [
            item.customerName,
            item.mobile,
            item.employmentType.replaceAll('_', ' '),
            item.requiredCard || '-',
            item.documentCount,
            <Status key="st" value={item.status} />,
          ])}
          empty="No credit card applications yet"
        />
      </section>

      <section className="panel">
        <div className="panel-heading"><h2>Recent Loan Applications</h2></div>
        <DataTable
          columns={['Customer', 'Loan Type', 'Amount Requested', 'City', 'Docs', 'Status']}
          rows={data.recentLoanApplications.map((item) => [
            item.customerName,
            item.loanType,
            formatCurrency(item.loanAmount),
            item.city || '-',
            item.documentCount,
            <Status key="st" value={item.status} />,
          ])}
          empty="No loan applications yet"
        />
      </section>
    </>
  )
}

export function CreditCardApplications({ setError }) {
  const [items, setItems] = useState([])
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [editing, setEditing] = useState(null)
  const [detail, setDetail] = useState(null)
  const [form, setForm] = useState(emptyCreditCard)
  const [formErrors, setFormErrors] = useState({})

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (search.trim()) params.set('keyword', search.trim())
    if (statusFilter) params.set('status', statusFilter)
    const query = params.toString() ? `?${params.toString()}` : ''
    api.finance.creditCards.list(query).then(setItems).catch((e) => setError(e.message))
  }, [search, statusFilter, setError])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setForm(emptyCreditCard)
    setFormErrors({})
    setEditing('new')
  }

  const openEdit = (item) => {
    setForm({
      customerName: item.customerName || '',
      mobile: item.mobile || '',
      email: item.email || '',
      employmentType: item.employmentType || 'SALARIED',
      monthlyIncome: item.monthlyIncome ?? '',
      city: item.city || '',
      requiredCard: item.requiredCard || '',
      status: item.status || 'NEW',
    })
    setFormErrors({})
    setEditing(item)
  }

  const validate = () => {
    const errs = {}
    if (!form.customerName.trim()) errs.customerName = 'Customer name is required'
    if (!/^[0-9]{10}$/.test(form.mobile.trim())) errs.mobile = 'Mobile must be exactly 10 digits'
    if (form.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      errs.email = 'Enter a valid email address'
    }
    if (form.monthlyIncome !== '' && Number(form.monthlyIncome) < 0) {
      errs.monthlyIncome = 'Monthly income cannot be negative'
    }
    if (!form.requiredCard.trim()) errs.requiredCard = 'Required card / product is mandatory'
    setFormErrors(errs)
    return Object.keys(errs).length === 0
  }

  const submit = async (e) => {
    e.preventDefault()
    if (!validate()) return
    const payload = {
      ...form,
      monthlyIncome: form.monthlyIncome === '' ? null : Number(form.monthlyIncome),
    }
    try {
      if (editing === 'new') {
        await api.finance.creditCards.create(payload)
      } else {
        await api.finance.creditCards.update(editing.id, payload)
      }
      setEditing(null)
      load()
    } catch (err) {
      if (err.fieldErrors) setFormErrors(err.fieldErrors)
      else setError(err.message)
    }
  }

  const changeStatus = async (id, status) => {
    try {
      await api.finance.creditCards.updateStatus(id, status)
      load()
      if (detail && detail.id === id) {
        setDetail((prev) => ({ ...prev, status }))
      }
    } catch (err) {
      setError(err.message)
    }
  }

  const remove = async (item) => {
    if (!window.confirm(`Delete credit card application for ${item.customerName}?`)) return
    try {
      await api.finance.creditCards.remove(item.id)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section className="panel">
      <div className="toolbar">
        <div className="filters">
          <input
            placeholder="Search customer, card, city, mobile..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">All Statuses</option>
            {CREDIT_CARD_STATUSES.map((st) => (
              <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
            ))}
          </select>
        </div>
        <button className="primary" onClick={openCreate}>+ New Credit Card Enquiry</button>
      </div>

      <DataTable
        columns={['Customer', 'Mobile / Email', 'Employment', 'Monthly Income', 'Required Card', 'Docs', 'Status', 'Actions']}
        rows={items.map((item) => [
          <button key="name" className="link-btn" onClick={() => setDetail(item)}>{item.customerName}</button>,
          `${item.mobile}${item.email ? ` / ${item.email}` : ''}`,
          item.employmentType.replaceAll('_', ' '),
          formatCurrency(item.monthlyIncome),
          item.requiredCard || '-',
          item.documentCount,
          <select
            key="status"
            className="inline-select"
            value={item.status}
            onChange={(e) => changeStatus(item.id, e.target.value)}
          >
            {CREDIT_CARD_STATUSES.map((st) => (
              <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
            ))}
          </select>,
          <div className="actions" key="act">
            <button onClick={() => setDetail(item)}>View</button>
            <button onClick={() => openEdit(item)}>Edit</button>
            <button className="danger" onClick={() => remove(item)}>Delete</button>
          </div>,
        ])}
        empty="No credit card enquiries/applications found"
      />

      {editing && (
        <Modal
          title={editing === 'new' ? 'New Credit Card Enquiry / Application' : `Edit: ${editing.customerName}`}
          onClose={() => setEditing(null)}
        >
          <form className="form-grid" onSubmit={submit} noValidate>
            <Field label="Customer Name" required error={formErrors.customerName}>
              <input value={form.customerName} onChange={(e) => setForm({ ...form, customerName: e.target.value })} />
            </Field>
            <Field label="Mobile Number (10 digits)" required error={formErrors.mobile}>
              <input value={form.mobile} onChange={(e) => setForm({ ...form, mobile: e.target.value })} />
            </Field>
            <Field label="Email" error={formErrors.email}>
              <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </Field>
            <Field label="City" error={formErrors.city}>
              <input value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
            </Field>
            <Field label="Employment Type" required error={formErrors.employmentType}>
              <select value={form.employmentType} onChange={(e) => setForm({ ...form, employmentType: e.target.value })}>
                {EMPLOYMENT_TYPES.map((t) => (
                  <option key={t} value={t}>{t.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </Field>
            <Field label="Monthly Income (₹)" error={formErrors.monthlyIncome}>
              <input
                type="number"
                min="0"
                value={form.monthlyIncome}
                onChange={(e) => setForm({ ...form, monthlyIncome: e.target.value })}
              />
            </Field>
            <Field label="Required Card / Product" required error={formErrors.requiredCard}>
              <input value={form.requiredCard} onChange={(e) => setForm({ ...form, requiredCard: e.target.value })} />
            </Field>
            <Field label="Application Status">
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                {CREDIT_CARD_STATUSES.map((st) => (
                  <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setEditing(null)}>Cancel</button>
              <button className="primary" type="submit">Save Application</button>
            </div>
          </form>
        </Modal>
      )}

      {detail && (
        <FinanceDetailModal
          kind="credit-card"
          item={detail}
          statuses={CREDIT_CARD_STATUSES}
          onStatusChange={(st) => changeStatus(detail.id, st)}
          onDocumentsChanged={load}
          onClose={() => setDetail(null)}
          setError={setError}
        />
      )}
    </section>
  )
}

export function LoanApplications({ setError }) {
  const [items, setItems] = useState([])
  const [search, setSearch] = useState('')
  const [loanTypeFilter, setLoanTypeFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [editing, setEditing] = useState(null)
  const [detail, setDetail] = useState(null)
  const [form, setForm] = useState(emptyLoan)
  const [formErrors, setFormErrors] = useState({})

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (search.trim()) params.set('keyword', search.trim())
    if (loanTypeFilter) params.set('loanType', loanTypeFilter)
    if (statusFilter) params.set('status', statusFilter)
    const query = params.toString() ? `?${params.toString()}` : ''
    api.finance.loans.list(query).then(setItems).catch((e) => setError(e.message))
  }, [search, loanTypeFilter, statusFilter, setError])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setForm(emptyLoan)
    setFormErrors({})
    setEditing('new')
  }

  const openEdit = (item) => {
    setForm({
      customerName: item.customerName || '',
      mobile: item.mobile || '',
      email: item.email || '',
      loanType: item.loanType || 'PERSONAL',
      employmentType: item.employmentType || 'SALARIED',
      monthlyIncome: item.monthlyIncome ?? '',
      loanAmount: item.loanAmount ?? '',
      purpose: item.purpose || '',
      city: item.city || '',
      status: item.status || 'NEW_ENQUIRY',
    })
    setFormErrors({})
    setEditing(item)
  }

  const validate = () => {
    const errs = {}
    if (!form.customerName.trim()) errs.customerName = 'Customer name is required'
    if (!/^[0-9]{10}$/.test(form.mobile.trim())) errs.mobile = 'Mobile must be exactly 10 digits'
    if (form.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      errs.email = 'Enter a valid email address'
    }
    if (form.monthlyIncome !== '' && Number(form.monthlyIncome) < 0) {
      errs.monthlyIncome = 'Monthly income cannot be negative'
    }
    if (form.loanAmount === '' || Number(form.loanAmount) <= 0) {
      errs.loanAmount = 'Loan amount must be greater than 0'
    }
    if (!form.purpose.trim()) errs.purpose = 'Purpose of loan is required'
    setFormErrors(errs)
    return Object.keys(errs).length === 0
  }

  const submit = async (e) => {
    e.preventDefault()
    if (!validate()) return
    const payload = {
      ...form,
      monthlyIncome: form.monthlyIncome === '' ? null : Number(form.monthlyIncome),
      loanAmount: Number(form.loanAmount),
    }
    try {
      if (editing === 'new') {
        await api.finance.loans.create(payload)
      } else {
        await api.finance.loans.update(editing.id, payload)
      }
      setEditing(null)
      load()
    } catch (err) {
      if (err.fieldErrors) setFormErrors(err.fieldErrors)
      else setError(err.message)
    }
  }

  const changeStatus = async (id, status) => {
    try {
      await api.finance.loans.updateStatus(id, status)
      load()
      if (detail && detail.id === id) {
        setDetail((prev) => ({ ...prev, status }))
      }
    } catch (err) {
      setError(err.message)
    }
  }

  const remove = async (item) => {
    if (!window.confirm(`Delete loan application for ${item.customerName}?`)) return
    try {
      await api.finance.loans.remove(item.id)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section className="panel">
      <div className="toolbar">
        <div className="filters">
          <input
            placeholder="Search customer, purpose, city, mobile..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <select value={loanTypeFilter} onChange={(e) => setLoanTypeFilter(e.target.value)}>
            <option value="">All Loan Types</option>
            {LOAN_TYPES.map((lt) => (
              <option key={lt} value={lt}>{lt}</option>
            ))}
          </select>
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">All Statuses</option>
            {LOAN_STATUSES.map((st) => (
              <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
            ))}
          </select>
        </div>
        <button className="primary" onClick={openCreate}>+ New Loan Enquiry</button>
      </div>

      <DataTable
        columns={['Customer', 'Loan Type', 'Employment / Business', 'Amount Requested', 'City', 'Docs', 'Status', 'Actions']}
        rows={items.map((item) => [
          <button key="name" className="link-btn" onClick={() => setDetail(item)}>{item.customerName}</button>,
          item.loanType,
          item.employmentType.replaceAll('_', ' '),
          formatCurrency(item.loanAmount),
          item.city || '-',
          item.documentCount,
          <select
            key="status"
            className="inline-select"
            value={item.status}
            onChange={(e) => changeStatus(item.id, e.target.value)}
          >
            {LOAN_STATUSES.map((st) => (
              <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
            ))}
          </select>,
          <div className="actions" key="act">
            <button onClick={() => setDetail(item)}>View</button>
            <button onClick={() => openEdit(item)}>Edit</button>
            <button className="danger" onClick={() => remove(item)}>Delete</button>
          </div>,
        ])}
        empty="No loan enquiries/applications found"
      />

      {editing && (
        <Modal
          title={editing === 'new' ? 'New Loan Enquiry / Application' : `Edit: ${editing.customerName}`}
          onClose={() => setEditing(null)}
        >
          <form className="form-grid" onSubmit={submit} noValidate>
            <Field label="Customer Name" required error={formErrors.customerName}>
              <input value={form.customerName} onChange={(e) => setForm({ ...form, customerName: e.target.value })} />
            </Field>
            <Field label="Mobile Number (10 digits)" required error={formErrors.mobile}>
              <input value={form.mobile} onChange={(e) => setForm({ ...form, mobile: e.target.value })} />
            </Field>
            <Field label="Email" error={formErrors.email}>
              <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </Field>
            <Field label="City" error={formErrors.city}>
              <input value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} />
            </Field>
            <Field label="Loan Type" required error={formErrors.loanType}>
              <select value={form.loanType} onChange={(e) => setForm({ ...form, loanType: e.target.value })}>
                {LOAN_TYPES.map((lt) => (
                  <option key={lt} value={lt}>{lt} LOAN</option>
                ))}
              </select>
            </Field>
            <Field label="Employment / Business Type" required error={formErrors.employmentType}>
              <select value={form.employmentType} onChange={(e) => setForm({ ...form, employmentType: e.target.value })}>
                {EMPLOYMENT_TYPES.map((t) => (
                  <option key={t} value={t}>{t.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </Field>
            <Field label="Monthly Income (₹)" error={formErrors.monthlyIncome}>
              <input
                type="number"
                min="0"
                value={form.monthlyIncome}
                onChange={(e) => setForm({ ...form, monthlyIncome: e.target.value })}
              />
            </Field>
            <Field label="Loan Amount Requested (₹)" required error={formErrors.loanAmount}>
              <input
                type="number"
                min="1"
                value={form.loanAmount}
                onChange={(e) => setForm({ ...form, loanAmount: e.target.value })}
              />
            </Field>
            <Field label="Purpose of Loan" required error={formErrors.purpose} className="full">
              <input value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} />
            </Field>
            <Field label="Application Status">
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                {LOAN_STATUSES.map((st) => (
                  <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
                ))}
              </select>
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setEditing(null)}>Cancel</button>
              <button className="primary" type="submit">Save Application</button>
            </div>
          </form>
        </Modal>
      )}

      {detail && (
        <FinanceDetailModal
          kind="loan"
          item={detail}
          statuses={LOAN_STATUSES}
          onStatusChange={(st) => changeStatus(detail.id, st)}
          onDocumentsChanged={load}
          onClose={() => setDetail(null)}
          setError={setError}
        />
      )}
    </section>
  )
}

function FinanceDetailModal({ kind, item, statuses, onStatusChange, onDocumentsChanged, onClose, setError }) {
  const [docs, setDocs] = useState([])
  const [docType, setDocType] = useState('ID_PROOF')
  const [file, setFile] = useState(null)
  const [uploading, setUploading] = useState(false)

  const docApi = kind === 'credit-card' ? api.finance.creditCards : api.finance.loans

  const loadDocs = useCallback(() => {
    docApi.documents(item.id).then(setDocs).catch((e) => setError(e.message))
  }, [docApi, item.id, setError])

  useEffect(() => { loadDocs() }, [loadDocs])

  const upload = async (e) => {
    e.preventDefault()
    if (!file) {
      setError('Please select a dummy/test document file to upload.')
      return
    }
    setUploading(true)
    try {
      await docApi.uploadDocument(item.id, docType, file)
      setFile(null)
      e.target.reset()
      loadDocs()
      onDocumentsChanged()
    } catch (err) {
      setError(err.message)
    } finally {
      setUploading(false)
    }
  }

  const toggleVerification = async (doc) => {
    const nextStatus = doc.verificationStatus === 'VERIFIED' ? 'RECEIVED' : 'VERIFIED'
    try {
      await api.finance.documents.updateVerification(doc.id, nextStatus)
      loadDocs()
    } catch (err) {
      setError(err.message)
    }
  }

  const removeDoc = async (doc) => {
    try {
      await api.finance.documents.remove(doc.id)
      loadDocs()
      onDocumentsChanged()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <Modal
      title={`${kind === 'credit-card' ? 'Credit Card' : 'Loan'} Application: ${item.customerName}`}
      onClose={onClose}
    >
      <div className="detail-grid">
        <div><span>Mobile</span><strong>{item.mobile}</strong></div>
        <div><span>Email</span><strong>{item.email || '-'}</strong></div>
        <div><span>City</span><strong>{item.city || '-'}</strong></div>
        <div><span>Employment / Business</span><strong>{item.employmentType.replaceAll('_', ' ')}</strong></div>
        <div><span>Monthly Income</span><strong>{formatCurrency(item.monthlyIncome)}</strong></div>
        {kind === 'credit-card' ? (
          <div><span>Required Card / Product</span><strong>{item.requiredCard || '-'}</strong></div>
        ) : (
          <>
            <div><span>Loan Type</span><strong>{item.loanType} LOAN</strong></div>
            <div><span>Loan Amount Requested</span><strong>{formatCurrency(item.loanAmount)}</strong></div>
            <div className="full"><span>Purpose of Loan</span><strong>{item.purpose || '-'}</strong></div>
          </>
        )}
        <div>
          <span>Manual Status Update</span>
          <select
            className="inline-select"
            value={item.status}
            onChange={(e) => onStatusChange(e.target.value)}
          >
            {statuses.map((st) => (
              <option key={st} value={st}>{st.replaceAll('_', ' ')}</option>
            ))}
          </select>
        </div>
      </div>

      <div className="lifecycle-strip">
        {statuses.map((st) => (
          <span key={st} className={`lifecycle-step ${item.status === st ? 'current' : ''}`}>
            {st.replaceAll('_', ' ')}
          </span>
        ))}
      </div>

      <h3 className="subhead">Required Documents (Dummy / Test Files Only)</h3>
      <form className="doc-upload-bar" onSubmit={upload}>
        <select value={docType} onChange={(e) => setDocType(e.target.value)}>
          {DOCUMENT_TYPES.map((dt) => (
            <option key={dt} value={dt}>{dt.replaceAll('_', ' ')}</option>
          ))}
        </select>
        <input type="file" accept=".pdf,.doc,.docx,.jpg,.jpeg,.png" onChange={(e) => setFile(e.target.files?.[0] || null)} />
        <button className="primary" type="submit" disabled={uploading}>
          {uploading ? 'Uploading...' : 'Upload Document'}
        </button>
      </form>

      <DataTable
        columns={['File Name', 'Document Type', 'File Check', 'Actions']}
        rows={docs.map((doc) => [
          doc.fileName,
          doc.documentType.replaceAll('_', ' '),
          <Status key="vs" value={doc.verificationStatus} />,
          <div className="actions" key="act">
            <a className="btn-link" href={api.finance.documents.downloadUrl(doc.id)} target="_blank" rel="noreferrer">
              Download
            </a>
            <button type="button" onClick={() => toggleVerification(doc)}>
              {doc.verificationStatus === 'VERIFIED' ? 'Mark Received' : 'Mark Checked'}
            </button>
            <button type="button" className="danger" onClick={() => removeDoc(doc)}>Delete</button>
          </div>,
        ])}
        empty="No documents uploaded yet for this application"
      />
    </Modal>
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
