import { useCallback, useEffect, useState } from 'react'
import { api } from '../api'

const emptyClient = {
  companyName: '',
  businessType: '',
  address: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  businessRequirements: '',
  status: 'ACTIVE',
}

const emptyLead = {
  leadName: '',
  contactPerson: '',
  phone: '',
  email: '',
  leadSource: 'Website',
  productService: '',
  status: 'NEW',
  assignedUserId: '',
  followupDate: '',
  remarks: '',
}

const emptyFollowup = {
  leadId: '',
  assignedUserId: '',
  followupDate: '',
  nextFollowupDate: '',
  remarks: '',
}

const LEAD_SOURCES = ['Website', 'Referral', 'Call', 'Event', 'Social Media', 'Other']
const LEAD_STATUSES = ['NEW', 'IN_PROGRESS', 'CONVERTED', 'LOST']

export function CrmDashboard({ setError }) {
  const [data, setData] = useState(null)

  const load = useCallback(
    () => api.crm.dashboard().then(setData).catch((e) => setError(e.message)),
    [setError],
  )
  useEffect(() => { load() }, [load])

  if (!data) return <div className="loading">Loading CRM dashboard...</div>

  const cards = [
    ['Total Leads', data.totalLeads],
    ['Active Leads', data.activeLeads],
    ['Converted Leads', data.convertedLeads],
    ['Pending Follow-ups', data.pendingFollowups],
    ['Clients (Active / Total)', `${data.activeClients} / ${data.totalClients}`],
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
        <div className="panel-heading">
          <h2>Client &amp; Follow-up Breakdown</h2>
        </div>
        <div className="detail-grid" style={{ padding: '16px 18px', marginBottom: 0 }}>
          <div><span>Active Clients</span><strong>{data.activeClients}</strong></div>
          <div><span>Inactive Clients</span><strong>{data.inactiveClients}</strong></div>
          <div><span>Lost Leads</span><strong>{data.lostLeads}</strong></div>
          <div><span>Upcoming Follow-ups</span><strong>{data.upcomingFollowups}</strong></div>
          <div><span>Pending Follow-ups</span><strong>{data.pendingFollowups}</strong></div>
          <div><span>Completed Follow-ups</span><strong>{data.completedFollowups}</strong></div>
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading"><h2>Pending Follow-ups Requiring Attention</h2></div>
        <DataTable
          columns={['Lead', 'Assigned Executive', 'Follow-up Date', 'Status', 'Remarks']}
          rows={data.pendingFollowupList.map((item) => [
            item.leadName,
            item.assignedUserName || '-',
            item.followupDate,
            <Status key="cat" value={item.category} />,
            item.remarks || '-',
          ])}
          empty="No pending follow-ups"
        />
      </section>
    </>
  )
}

export function Clients({ setError }) {
  const [clients, setClients] = useState([])
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('')
  const [editing, setEditing] = useState(null)
  const [detail, setDetail] = useState(null)
  const [detailLeads, setDetailLeads] = useState([])
  const [form, setForm] = useState(emptyClient)
  const [formErrors, setFormErrors] = useState({})

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (search.trim()) params.set('keyword', search.trim())
    if (status) params.set('status', status)
    const query = params.toString() ? `?${params.toString()}` : ''
    api.crm.clients.list(query).then(setClients).catch((e) => setError(e.message))
  }, [search, status, setError])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setEditing('new')
    setForm(emptyClient)
    setFormErrors({})
  }

  const openEdit = (client) => {
    setEditing(client.id)
    setForm({
      companyName: client.companyName || '',
      businessType: client.businessType || '',
      address: client.address || '',
      contactPerson: client.contactPerson || '',
      contactPhone: client.contactPhone || '',
      contactEmail: client.contactEmail || '',
      businessRequirements: client.businessRequirements || '',
      status: client.status || 'ACTIVE',
    })
    setFormErrors({})
  }

  const openDetail = async (client) => {
    try {
      const [clientData, relatedLeads] = await Promise.all([
        api.crm.clients.get(client.id),
        api.crm.clients.leads(client.id),
      ])
      setDetail(clientData)
      setDetailLeads(relatedLeads)
    } catch (e) {
      setError(e.message)
    }
  }

  const validate = () => {
    const errs = {}
    if (!form.companyName.trim()) errs.companyName = 'Company name is required'
    if (!form.contactPerson.trim()) errs.contactPerson = 'Contact person is required'
    if (form.contactPhone && !/^[0-9]{10}$/.test(form.contactPhone.trim())) {
      errs.contactPhone = 'Phone number must be exactly 10 digits'
    }
    if (form.contactEmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.contactEmail.trim())) {
      errs.contactEmail = 'Enter a valid email address'
    }
    setFormErrors(errs)
    return Object.keys(errs).length === 0
  }

  const save = async (e) => {
    e.preventDefault()
    if (!validate()) return
    try {
      if (editing === 'new') {
        await api.crm.clients.create(form)
      } else {
        await api.crm.clients.update(editing, form)
      }
      setEditing(null)
      load()
    } catch (err) {
      if (err.fieldErrors) setFormErrors(err.fieldErrors)
      else setError(err.message)
    }
  }

  const toggleStatus = async (client) => {
    const next = client.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
    try {
      await api.crm.clients.updateStatus(client.id, next)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const remove = async (client) => {
    if (!window.confirm(`Delete client "${client.companyName}"?`)) return
    try {
      await api.crm.clients.remove(client.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="toolbar">
          <input
            placeholder="Search company or contact..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">All statuses</option>
            <option value="ACTIVE">ACTIVE</option>
            <option value="INACTIVE">INACTIVE</option>
          </select>
        </div>
        <button className="primary" onClick={openCreate}>+ Register Client</button>
      </div>

      <DataTable
        columns={['Company', 'Contact Person', 'Contact Info', 'Requirements', 'Status', 'Actions']}
        rows={clients.map((item) => [
          <div key="co"><strong>{item.companyName}</strong><small>{item.businessType || 'General'}</small></div>,
          item.contactPerson,
          <div key="info">{item.contactPhone || '-'}<small>{item.contactEmail || '-'}</small></div>,
          item.businessRequirements || '-',
          <Status key="st" value={item.status} />,
          <div className="actions" key="act">
            <button onClick={() => openDetail(item)}>View</button>
            <button onClick={() => openEdit(item)}>Edit</button>
            <button onClick={() => toggleStatus(item)}>
              {item.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
            </button>
            <button className="danger" onClick={() => remove(item)}>Delete</button>
          </div>,
        ])}
        empty="No clients registered"
      />

      {editing !== null && (
        <Modal title={editing === 'new' ? 'Register Client' : 'Edit Client'} onClose={() => setEditing(null)}>
          <form className="form-grid" onSubmit={save} noValidate>
            <Field label="Company Name" required error={formErrors.companyName}>
              <input value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} />
            </Field>
            <Field label="Business Type" error={formErrors.businessType}>
              <input placeholder="e.g. IT Services, Trading" value={form.businessType} onChange={(e) => setForm({ ...form, businessType: e.target.value })} />
            </Field>
            <Field label="Contact Person" required error={formErrors.contactPerson}>
              <input value={form.contactPerson} onChange={(e) => setForm({ ...form, contactPerson: e.target.value })} />
            </Field>
            <Field label="Contact Phone" error={formErrors.contactPhone}>
              <input placeholder="10-digit mobile" value={form.contactPhone} onChange={(e) => setForm({ ...form, contactPhone: e.target.value })} />
            </Field>
            <Field label="Contact Email" error={formErrors.contactEmail}>
              <input type="email" value={form.contactEmail} onChange={(e) => setForm({ ...form, contactEmail: e.target.value })} />
            </Field>
            <Field label="Client Status" error={formErrors.status}>
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                <option value="ACTIVE">ACTIVE</option>
                <option value="INACTIVE">INACTIVE</option>
              </select>
            </Field>
            <Field label="Address" className="full" error={formErrors.address}>
              <input value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
            </Field>
            <Field label="Business Requirements" className="full" error={formErrors.businessRequirements}>
              <textarea rows="3" value={form.businessRequirements} onChange={(e) => setForm({ ...form, businessRequirements: e.target.value })} />
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setEditing(null)}>Cancel</button>
              <button className="primary" type="submit">Save Client</button>
            </div>
          </form>
        </Modal>
      )}

      {detail && (
        <Modal title={`Client: ${detail.companyName}`} onClose={() => setDetail(null)}>
          <div className="detail-grid">
            <div><span>Business Type</span><strong>{detail.businessType || '-'}</strong></div>
            <div><span>Contact Person</span><strong>{detail.contactPerson}</strong></div>
            <div><span>Status</span><strong><Status value={detail.status} /></strong></div>
            <div><span>Phone</span><strong>{detail.contactPhone || '-'}</strong></div>
            <div><span>Email</span><strong>{detail.contactEmail || '-'}</strong></div>
            <div><span>Address</span><strong>{detail.address || '-'}</strong></div>
            <div className="full"><span>Business Requirements</span><strong>{detail.businessRequirements || '-'}</strong></div>
          </div>
          <h3 style={{ fontSize: 16, marginBottom: 10 }}>Related Leads ({detailLeads.length})</h3>
          <DataTable
            columns={['Lead Name', 'Source', 'Product/Service', 'Executive', 'Status']}
            rows={detailLeads.map((l) => [
              l.leadName,
              l.leadSource || '-',
              l.productService || '-',
              l.assignedUserName || '-',
              <Status key="s" value={l.status} />,
            ])}
            empty="No leads linked to this client"
          />
        </Modal>
      )}
    </section>
  )
}

export function Leads({ setError }) {
  const [leads, setLeads] = useState([])
  const [executives, setExecutives] = useState([])
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('')
  const [editing, setEditing] = useState(null)
  const [detail, setDetail] = useState(null)
  const [detailFollowups, setDetailFollowups] = useState([])
  const [form, setForm] = useState(emptyLead)
  const [formErrors, setFormErrors] = useState({})

  const load = useCallback(() => {
    const params = new URLSearchParams()
    if (search.trim()) params.set('keyword', search.trim())
    if (status) params.set('status', status)
    const query = params.toString() ? `?${params.toString()}` : ''
    api.crm.leads.list(query).then(setLeads).catch((e) => setError(e.message))
  }, [search, status, setError])

  useEffect(() => { load() }, [load])
  useEffect(() => {
    api.crm.executives().then(setExecutives).catch((e) => setError(e.message))
  }, [setError])

  const openCreate = () => {
    setEditing('new')
    setForm(emptyLead)
    setFormErrors({})
  }

  const openEdit = (lead) => {
    setEditing(lead.id)
    setForm({
      leadName: lead.leadName || '',
      contactPerson: lead.contactPerson || '',
      phone: lead.phone || '',
      email: lead.email || '',
      leadSource: lead.leadSource || 'Website',
      productService: lead.productService || '',
      status: lead.status || 'NEW',
      assignedUserId: lead.assignedUserId ? String(lead.assignedUserId) : '',
      followupDate: '',
      remarks: lead.remarks || '',
    })
    setFormErrors({})
  }

  const openDetail = async (lead) => {
    try {
      const [leadData, history] = await Promise.all([
        api.crm.leads.get(lead.id),
        api.crm.followups.list(`?leadId=${lead.id}`),
      ])
      setDetail(leadData)
      setDetailFollowups(history)
    } catch (e) {
      setError(e.message)
    }
  }

  const validate = () => {
    const errs = {}
    if (!form.leadName.trim()) errs.leadName = 'Lead name is required'
    if (!form.leadSource.trim()) errs.leadSource = 'Lead source is required'
    if (!form.productService.trim()) errs.productService = 'Product/Service required is mandatory'
    if (form.phone && !/^[0-9]{10}$/.test(form.phone.trim())) {
      errs.phone = 'Phone number must be exactly 10 digits'
    }
    if (form.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      errs.email = 'Enter a valid email address'
    }
    setFormErrors(errs)
    return Object.keys(errs).length === 0
  }

  const save = async (e) => {
    e.preventDefault()
    if (!validate()) return
    const payload = {
      ...form,
      assignedUserId: form.assignedUserId ? Number(form.assignedUserId) : null,
      followupDate: form.followupDate || null,
    }
    try {
      if (editing === 'new') {
        await api.crm.leads.create(payload)
      } else {
        await api.crm.leads.update(editing, payload)
      }
      setEditing(null)
      load()
    } catch (err) {
      if (err.fieldErrors) setFormErrors(err.fieldErrors)
      else setError(err.message)
    }
  }

  const assignExecutive = async (lead, userId) => {
    if (!userId) return
    try {
      await api.crm.leads.assign(lead.id, Number(userId))
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const changeStatus = async (lead, newStatus) => {
    try {
      await api.crm.leads.updateStatus(lead.id, newStatus)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const convertLead = async (lead) => {
    if (!window.confirm(`Convert "${lead.leadName}" to an Active Client?`)) return
    try {
      await api.crm.leads.convert(lead.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const remove = async (lead) => {
    if (!window.confirm(`Delete lead "${lead.leadName}"?`)) return
    try {
      await api.crm.leads.remove(lead.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="toolbar">
          <input
            placeholder="Search lead, source, service..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">All statuses</option>
            {LEAD_STATUSES.map((s) => <option key={s} value={s}>{s.replaceAll('_', ' ')}</option>)}
          </select>
        </div>
        <button className="primary" onClick={openCreate}>+ Add Lead</button>
      </div>

      <DataTable
        columns={['Lead', 'Source & Service', 'Assigned Executive', 'Next Follow-up', 'Status', 'Actions']}
        rows={leads.map((item) => [
          <div key="ld">
            <strong>{item.leadName}</strong>
            <small>{item.contactPerson || '-'} {item.phone ? `• ${item.phone}` : ''}</small>
          </div>,
          <div key="src">{item.productService}<small>Source: {item.leadSource}</small></div>,
          <select
            key="exec"
            value={item.assignedUserId || ''}
            onChange={(e) => assignExecutive(item, e.target.value)}
            style={{ height: 32, border: '1px solid #d7dde7', borderRadius: 6, padding: '0 6px' }}
          >
            <option value="">Unassigned</option>
            {executives.map((ex) => (
              <option key={ex.id} value={ex.id}>{ex.fullName}</option>
            ))}
          </select>,
          item.nextFollowupDate || '-',
          <Status key="st" value={item.status} />,
          <div className="actions" key="act">
            <button onClick={() => openDetail(item)}>View</button>
            <button onClick={() => openEdit(item)}>Edit</button>
            {item.status !== 'CONVERTED' && item.status !== 'LOST' && (
              <button className="primary-outline" onClick={() => convertLead(item)}>Convert</button>
            )}
            {item.status !== 'LOST' && item.status !== 'CONVERTED' && (
              <button onClick={() => changeStatus(item, 'LOST')}>Mark Lost</button>
            )}
            <button className="danger" onClick={() => remove(item)}>Delete</button>
          </div>,
        ])}
        empty="No leads found"
      />

      {editing !== null && (
        <Modal title={editing === 'new' ? 'Add New Lead' : 'Edit Lead'} onClose={() => setEditing(null)}>
          <form className="form-grid" onSubmit={save} noValidate>
            <Field label="Lead / Company Name" required error={formErrors.leadName}>
              <input value={form.leadName} onChange={(e) => setForm({ ...form, leadName: e.target.value })} />
            </Field>
            <Field label="Contact Person" error={formErrors.contactPerson}>
              <input value={form.contactPerson} onChange={(e) => setForm({ ...form, contactPerson: e.target.value })} />
            </Field>
            <Field label="Phone" error={formErrors.phone}>
              <input placeholder="10-digit mobile" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </Field>
            <Field label="Email" error={formErrors.email}>
              <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            </Field>
            <Field label="Lead Source" required error={formErrors.leadSource}>
              <select value={form.leadSource} onChange={(e) => setForm({ ...form, leadSource: e.target.value })}>
                {LEAD_SOURCES.map((src) => <option key={src} value={src}>{src}</option>)}
              </select>
            </Field>
            <Field label="Product / Service Required" required error={formErrors.productService}>
              <input placeholder="e.g. Recruitment services, Business loan" value={form.productService} onChange={(e) => setForm({ ...form, productService: e.target.value })} />
            </Field>
            <Field label="Lead Status" error={formErrors.status}>
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                {LEAD_STATUSES.map((s) => <option key={s} value={s}>{s.replaceAll('_', ' ')}</option>)}
              </select>
            </Field>
            <Field label="Assigned Executive" error={formErrors.assignedUserId}>
              <select value={form.assignedUserId} onChange={(e) => setForm({ ...form, assignedUserId: e.target.value })}>
                <option value="">Select executive</option>
                {executives.map((ex) => (
                  <option key={ex.id} value={ex.id}>{ex.fullName} ({ex.roleName})</option>
                ))}
              </select>
            </Field>
            {editing === 'new' && (
              <Field label="Initial Follow-up Date (optional)" error={formErrors.followupDate}>
                <input type="date" value={form.followupDate} onChange={(e) => setForm({ ...form, followupDate: e.target.value })} />
              </Field>
            )}
            <Field label="Remarks" className="full" error={formErrors.remarks}>
              <textarea rows="3" value={form.remarks} onChange={(e) => setForm({ ...form, remarks: e.target.value })} />
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setEditing(null)}>Cancel</button>
              <button className="primary" type="submit">Save Lead</button>
            </div>
          </form>
        </Modal>
      )}

      {detail && (
        <Modal title={`Lead: ${detail.leadName}`} onClose={() => setDetail(null)}>
          <div className="detail-grid">
            <div><span>Lead Source</span><strong>{detail.leadSource || '-'}</strong></div>
            <div><span>Product / Service</span><strong>{detail.productService || '-'}</strong></div>
            <div><span>Status</span><strong><Status value={detail.status} /></strong></div>
            <div><span>Contact Person</span><strong>{detail.contactPerson || '-'}</strong></div>
            <div><span>Phone / Email</span><strong>{detail.phone || '-'} / {detail.email || '-'}</strong></div>
            <div><span>Assigned Executive</span><strong>{detail.assignedUserName || 'Unassigned'}</strong></div>
            <div><span>Linked Client</span><strong>{detail.clientCompanyName || 'Not converted yet'}</strong></div>
            <div><span>Next Follow-up</span><strong>{detail.nextFollowupDate || '-'}</strong></div>
            <div className="full"><span>Remarks</span><strong>{detail.remarks || '-'}</strong></div>
          </div>
          <h3 style={{ fontSize: 16, marginBottom: 10 }}>Follow-up History ({detailFollowups.length})</h3>
          <DataTable
            columns={['Follow-up Date', 'Next Date', 'Executive', 'Status', 'Remarks']}
            rows={detailFollowups.map((f) => [
              f.followupDate,
              f.nextFollowupDate || '-',
              f.assignedUserName || '-',
              <Status key="c" value={f.category} />,
              f.remarks || '-',
            ])}
            empty="No follow-up history for this lead"
          />
        </Modal>
      )}
    </section>
  )
}

export function Followups({ setError }) {
  const [followups, setFollowups] = useState([])
  const [leads, setLeads] = useState([])
  const [executives, setExecutives] = useState([])
  const [category, setCategory] = useState('UPCOMING')
  const [showSchedule, setShowSchedule] = useState(false)
  const [completing, setCompleting] = useState(null)
  const [form, setForm] = useState(emptyFollowup)
  const [completeForm, setCompleteForm] = useState({ nextFollowupDate: '', remarks: '' })
  const [formErrors, setFormErrors] = useState({})

  const load = useCallback(() => {
    const query = category ? `?category=${category}` : ''
    api.crm.followups.list(query).then(setFollowups).catch((e) => setError(e.message))
  }, [category, setError])

  useEffect(() => { load() }, [load])
  useEffect(() => {
    Promise.all([api.crm.leads.list(), api.crm.executives()])
      .then(([leadData, execData]) => {
        setLeads(leadData)
        setExecutives(execData)
      })
      .catch((e) => setError(e.message))
  }, [setError])

  const openSchedule = () => {
    setForm(emptyFollowup)
    setFormErrors({})
    setShowSchedule(true)
  }

  const schedule = async (e) => {
    e.preventDefault()
    const errs = {}
    if (!form.leadId) errs.leadId = 'Select a lead'
    if (!form.followupDate) errs.followupDate = 'Follow-up date is required'
    setFormErrors(errs)
    if (Object.keys(errs).length > 0) return

    try {
      await api.crm.followups.schedule({
        leadId: Number(form.leadId),
        assignedUserId: form.assignedUserId ? Number(form.assignedUserId) : null,
        followupDate: form.followupDate,
        nextFollowupDate: form.nextFollowupDate || null,
        remarks: form.remarks,
      })
      setShowSchedule(false)
      load()
    } catch (err) {
      if (err.fieldErrors) setFormErrors(err.fieldErrors)
      else setError(err.message)
    }
  }

  const openComplete = (item) => {
    setCompleting(item)
    setCompleteForm({ nextFollowupDate: '', remarks: item.remarks || '' })
  }

  const submitComplete = async (e) => {
    e.preventDefault()
    try {
      await api.crm.followups.complete(completing.id, {
        nextFollowupDate: completeForm.nextFollowupDate || null,
        remarks: completeForm.remarks,
      })
      setCompleting(null)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const remove = async (item) => {
    if (!window.confirm('Delete this follow-up record?')) return
    try {
      await api.crm.followups.remove(item.id)
      load()
    } catch (e) {
      setError(e.message)
    }
  }

  const tabs = [
    ['UPCOMING', 'Upcoming'],
    ['PENDING', 'Pending'],
    ['COMPLETED', 'Completed'],
    ['', 'All'],
  ]

  return (
    <section className="panel">
      <div className="panel-heading">
        <div className="tab-bar">
          {tabs.map(([key, label]) => (
            <button
              key={label}
              className={category === key ? 'active' : ''}
              onClick={() => setCategory(key)}
            >
              {label}
            </button>
          ))}
        </div>
        <button className="primary" onClick={openSchedule}>+ Schedule Follow-up</button>
      </div>

      <DataTable
        columns={['Lead', 'Assigned Executive', 'Follow-up Date', 'Next Follow-up Date', 'Status', 'Remarks', 'Actions']}
        rows={followups.map((item) => [
          item.leadName,
          item.assignedUserName || '-',
          item.followupDate,
          item.nextFollowupDate || '-',
          <Status key="cat" value={item.category} />,
          item.remarks || '-',
          <div className="actions" key="act">
            {item.status === 'SCHEDULED' && (
              <button className="primary-outline" onClick={() => openComplete(item)}>Complete</button>
            )}
            <button className="danger" onClick={() => remove(item)}>Delete</button>
          </div>,
        ])}
        empty="No follow-ups in this category"
      />

      {showSchedule && (
        <Modal title="Schedule Follow-up" onClose={() => setShowSchedule(false)}>
          <form className="form-grid" onSubmit={schedule} noValidate>
            <Field label="Lead" required error={formErrors.leadId}>
              <select value={form.leadId} onChange={(e) => setForm({ ...form, leadId: e.target.value })}>
                <option value="">Select lead</option>
                {leads.map((l) => (
                  <option key={l.id} value={l.id}>{l.leadName} ({l.status})</option>
                ))}
              </select>
            </Field>
            <Field label="Assigned Executive" error={formErrors.assignedUserId}>
              <select value={form.assignedUserId} onChange={(e) => setForm({ ...form, assignedUserId: e.target.value })}>
                <option value="">Use lead&apos;s executive</option>
                {executives.map((ex) => (
                  <option key={ex.id} value={ex.id}>{ex.fullName}</option>
                ))}
              </select>
            </Field>
            <Field label="Follow-up Date" required error={formErrors.followupDate}>
              <input type="date" value={form.followupDate} onChange={(e) => setForm({ ...form, followupDate: e.target.value })} />
            </Field>
            <Field label="Next Follow-up Date (optional)" error={formErrors.nextFollowupDate}>
              <input type="date" value={form.nextFollowupDate} onChange={(e) => setForm({ ...form, nextFollowupDate: e.target.value })} />
            </Field>
            <Field label="Remarks" className="full" error={formErrors.remarks}>
              <textarea rows="3" value={form.remarks} onChange={(e) => setForm({ ...form, remarks: e.target.value })} />
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setShowSchedule(false)}>Cancel</button>
              <button className="primary" type="submit">Schedule</button>
            </div>
          </form>
        </Modal>
      )}

      {completing && (
        <Modal title={`Complete Follow-up: ${completing.leadName}`} onClose={() => setCompleting(null)}>
          <form className="form-grid" onSubmit={submitComplete} noValidate>
            <Field label="Next Follow-up Date (auto-schedules next follow-up)">
              <input
                type="date"
                value={completeForm.nextFollowupDate}
                onChange={(e) => setCompleteForm({ ...completeForm, nextFollowupDate: e.target.value })}
              />
            </Field>
            <Field label="Completion Remarks" className="full">
              <textarea
                rows="3"
                value={completeForm.remarks}
                onChange={(e) => setCompleteForm({ ...completeForm, remarks: e.target.value })}
              />
            </Field>
            <div className="form-actions full">
              <button type="button" onClick={() => setCompleting(null)}>Cancel</button>
              <button className="primary" type="submit">Mark Completed</button>
            </div>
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
