import { useEffect, useMemo, useState } from 'react'
import api from '../api/client'
import { useAuth } from '../context/AuthContext'

function Section({ title, children }) {
  return (
    <section className="card">
      <h2 className="section-title">{title}</h2>
      {children}
    </section>
  )
}

export default function Dashboard({ view = 'home' }) {
  const { profile } = useAuth()
  const role = profile?.role
  const isAdmin = role === 'ADMIN'
  const isManager = role === 'MANAGER'
  const isStaff = role === 'STAFF'

  const [inventory, setInventory] = useState([])
  const [warehouses, setWarehouses] = useState([])
  const [orders, setOrders] = useState([])
  const [shipments, setShipments] = useState([])
  const [managerQueue, setManagerQueue] = useState([])
  const [staffQueue, setStaffQueue] = useState([])
  const [error, setError] = useState('')

  const [newItem, setNewItem] = useState({ sku: '', name: '', quantity: 0, locationCode: '' })
  const [newWarehouse, setNewWarehouse] = useState({ name: '', address: '', capacity: 0 })
  const [newOrder, setNewOrder] = useState({
    orderNumber: '',
    orderType: 'INBOUND',
    warehouseId: '',
    binId: '',
    deliveryAddress: '',
    sku: '',
    quantity: 1,
  })

  const [selectedWarehouseId, setSelectedWarehouseId] = useState('')
  const [layout, setLayout] = useState(null)
  const [zoneForm, setZoneForm] = useState({ warehouseId: '', name: '' })
  const [rackForm, setRackForm] = useState({ zoneId: '', name: '' })
  const [binForm, setBinForm] = useState({ rackId: '', code: '', capacity: 1 })

  const [trackInputs, setTrackInputs] = useState({})
  const [mapShipment, setMapShipment] = useState(null)
  const [orderSearchId, setOrderSearchId] = useState('')

  const warehousesById = useMemo(() => {
    const map = {}
    warehouses.forEach((w) => { map[w.id] = w })
    return map
  }, [warehouses])

  const loadLayout = async (warehouseId) => {
    if (!warehouseId) {
      setLayout(null)
      return
    }
    try {
      const { data } = await api.get(`/api/v1/warehouses/${warehouseId}/layout`)
      setLayout(data)
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to load warehouse layout')
    }
  }

  const loadAll = async () => {
    try {
      setError('')
      const baseCalls = [
        api.get('/api/v1/inventory?page=0&size=50'),
        api.get('/api/v1/warehouses?page=0&size=50'),
        api.get('/api/v1/orders?page=0&size=50'),
        api.get('/api/v1/shipments?page=0&size=50'),
      ]
      const queueCalls = []
      if (isManager) queueCalls.push(api.get('/api/v1/orders/manager/queue?page=0&size=50'))
      if (isStaff) queueCalls.push(api.get('/api/v1/orders/staff/queue?page=0&size=50'))

      const responses = await Promise.all([...baseCalls, ...queueCalls])
      const inv = responses[0].data.content || []
      const wh = responses[1].data.content || []
      const ord = responses[2].data.content || []
      const shp = responses[3].data.content || []

      setInventory(inv)
      setWarehouses(wh)
      setOrders(ord)
      setShipments(shp)

      if (shp.length > 0 && !mapShipment) {
        const firstMapped = shp.find((s) => s.latitude != null && s.longitude != null)
        if (firstMapped) setMapShipment(firstMapped)
      }

      let idx = 4
      if (isManager) {
        setManagerQueue(responses[idx].data.content || [])
        idx += 1
      }
      if (isStaff) {
        setStaffQueue(responses[idx].data.content || [])
      }

      const defaultWarehouseId = selectedWarehouseId || (wh[0]?.id ? String(wh[0].id) : '')
      if (defaultWarehouseId) {
        setSelectedWarehouseId(defaultWarehouseId)
        setZoneForm((p) => ({ ...p, warehouseId: defaultWarehouseId }))
        await loadLayout(defaultWarehouseId)
      }
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to load data')
    }
  }

  useEffect(() => {
    loadAll()
  }, [role])

  const createInventoryItem = async (e) => {
    e.preventDefault()
    try {
      await api.post('/api/v1/inventory', { ...newItem, quantity: Number(newItem.quantity) })
      setNewItem({ sku: '', name: '', quantity: 0, locationCode: '' })
      loadAll()
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to add inventory item')
    }
  }

  const createWarehouse = async (e) => {
    e.preventDefault()
    try {
      await api.post('/api/v1/warehouses', { ...newWarehouse, capacity: Number(newWarehouse.capacity) })
      setNewWarehouse({ name: '', address: '', capacity: 0 })
      loadAll()
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to create warehouse')
    }
  }

  const createZone = async (e) => {
    e.preventDefault()
    try {
      await api.post(`/api/v1/warehouses/${Number(zoneForm.warehouseId)}/zones`, { name: zoneForm.name })
      setZoneForm((p) => ({ ...p, name: '' }))
      loadLayout(zoneForm.warehouseId)
      loadAll()
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to create zone')
    }
  }

  const createRack = async (e) => {
    e.preventDefault()
    try {
      await api.post(`/api/v1/warehouses/zones/${Number(rackForm.zoneId)}/racks`, { name: rackForm.name })
      setRackForm({ zoneId: '', name: '' })
      loadLayout(selectedWarehouseId)
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to create rack')
    }
  }

  const createBin = async (e) => {
    e.preventDefault()
    try {
      await api.post(`/api/v1/warehouses/racks/${Number(binForm.rackId)}/bins`, {
        code: binForm.code,
        capacity: Number(binForm.capacity),
      })
      setBinForm({ rackId: '', code: '', capacity: 1 })
      loadLayout(selectedWarehouseId)
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to create bin')
    }
  }

  const createOrder = async (e) => {
    e.preventDefault()
    try {
      await api.post('/api/v1/orders', {
        orderNumber: newOrder.orderNumber,
        orderType: newOrder.orderType,
        warehouseId: newOrder.warehouseId ? Number(newOrder.warehouseId) : null,
        binId: newOrder.binId ? Number(newOrder.binId) : null,
        deliveryAddress: newOrder.deliveryAddress || null,
        items: [{ sku: newOrder.sku, quantity: Number(newOrder.quantity) }],
      })
      setNewOrder({ orderNumber: '', orderType: 'INBOUND', warehouseId: '', binId: '', deliveryAddress: '', sku: '', quantity: 1 })
      loadAll()
    } catch (e1) {
      setError(e1.response?.data?.message || 'Failed to create order')
    }
  }

  const cancelOrder = async (orderId) => {
    try {
      await api.patch(`/api/v1/orders/${orderId}/cancel`)
      loadAll()
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to cancel order')
    }
  }

  const managerReview = async (orderId, approved) => {
    const remarks = window.prompt(approved ? 'Approval remarks (optional)' : 'Rejection reason') || ''
    try {
      await api.patch(`/api/v1/orders/${orderId}/manager-review`, { approved, remarks })
      loadAll()
    } catch (e) {
      setError(e.response?.data?.message || 'Manager review failed')
    }
  }

  const executeOrder = async (order) => {
    const driverName = order.orderType === 'OUTBOUND' ? (window.prompt('Driver name') || 'Unassigned Driver') : null
    const deliveryAddress = order.orderType === 'OUTBOUND' ? (window.prompt('Delivery address', order.deliveryAddress || '') || order.deliveryAddress) : null

    try {
      await api.patch(`/api/v1/orders/${order.id}/staff-execute`, {
        driverName,
        deliveryAddress,
        notes: 'Executed by staff',
      })
      loadAll()
    } catch (e) {
      setError(e.response?.data?.message || 'Staff execution failed')
    }
  }

  const updateTracking = async (shipmentId) => {
    const input = trackInputs[shipmentId] || {}
    try {
      await api.patch(`/api/v1/shipments/${shipmentId}/tracking`, {
        latitude: Number(input.latitude),
        longitude: Number(input.longitude),
        status: input.status || 'IN_TRANSIT',
      })
      loadAll()
    } catch (e) {
      setError(e.response?.data?.message || 'Tracking update failed')
    }
  }

  const cancelShipment = async (shipmentId) => {
    try {
      await api.patch(`/api/v1/shipments/${shipmentId}/cancel`)
      loadAll()
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to cancel shipment')
    }
  }

  const mapUrl = mapShipment?.latitude != null && mapShipment?.longitude != null
    ? `https://maps.google.com/maps?q=${mapShipment.latitude},${mapShipment.longitude}&z=15&output=embed`
    : ''

  const showShipmentTracking = isAdmin
    ? view === 'home' || view === 'tracking'
    : isManager && view === 'tracking'

  const filteredOrders = orderSearchId.trim()
    ? orders.filter((o) => String(o.id) === orderSearchId.trim())
    : orders

  return (
    <div className="dashboard-grid">
      {error && <p className="error error-banner full-width">{error}</p>}

      <Section title="Role Overview">
        <p><strong>Logged in as:</strong> {role}</p>
        {isAdmin && <p>Admin can create/cancel orders, manage warehouses and inventory, and track/cancel shipments.</p>}
        {isManager && <p>Manager validates inbound capacity/outbound stock and approves or rejects requests.</p>}
        {isStaff && <p>Staff executes approved orders assigned by manager.</p>}
      </Section>

      {(view === 'home' || view === 'orders') && (
        <Section title={view === 'orders' ? 'Past Orders' : 'Orders'}>
          {isAdmin && view === 'home' && (
            <form onSubmit={createOrder} className="form-grid">
              <input placeholder="Order Number" value={newOrder.orderNumber} onChange={(e) => setNewOrder((p) => ({ ...p, orderNumber: e.target.value }))} required />
              <select value={newOrder.orderType} onChange={(e) => setNewOrder((p) => ({ ...p, orderType: e.target.value }))}>
                <option value="INBOUND">Inbound</option>
                <option value="OUTBOUND">Outbound</option>
              </select>
              <input placeholder="Warehouse ID (optional if bin selected)" value={newOrder.warehouseId} onChange={(e) => setNewOrder((p) => ({ ...p, warehouseId: e.target.value }))} />
              <input placeholder="Bin ID (required for inbound bin-capacity validation)" value={newOrder.binId} onChange={(e) => setNewOrder((p) => ({ ...p, binId: e.target.value }))} />
              <input placeholder="Delivery address (for outbound)" value={newOrder.deliveryAddress} onChange={(e) => setNewOrder((p) => ({ ...p, deliveryAddress: e.target.value }))} />
              <input placeholder="Item SKU" value={newOrder.sku} onChange={(e) => setNewOrder((p) => ({ ...p, sku: e.target.value }))} required />
              <input type="number" placeholder="Item Qty" value={newOrder.quantity} onChange={(e) => setNewOrder((p) => ({ ...p, quantity: e.target.value }))} required />
              <button>Create Order</button>
            </form>
          )}
          {(view === 'orders' || !isAdmin) && (
            <>
              <input
                className="search-input"
                placeholder="Search by Order ID"
                value={orderSearchId}
                onChange={(e) => setOrderSearchId(e.target.value)}
              />
              <ul>
              {filteredOrders.map((o) => (
                <li key={o.id}>
                  ID: {o.id} | {o.orderType} | {o.orderNumber} | {o.status}
                  {o.warehouseId ? ` | WH: ${o.warehouseName || warehousesById[o.warehouseId]?.name || o.warehouseId}` : ''}
                  {o.binCode ? ` | Bin: ${o.binCode}` : ''}
                  {o.managerRemarks ? ` | Manager: ${o.managerRemarks}` : ''}
                  {isAdmin && o.status !== 'COMPLETED' && o.status !== 'CANCELLED' && (
                    <button style={{ marginLeft: '8px' }} onClick={() => cancelOrder(o.id)}>Cancel</button>
                  )}
                </li>
              ))}
            </ul>
            </>
          )}
        </Section>
      )}

      {isManager && (
        <Section title="Manager Approval Queue">
          <ul>
            {managerQueue.map((o) => (
              <li key={o.id}>
                {o.orderType} | {o.orderNumber} | Qty: {o.items?.reduce((acc, i) => acc + i.quantity, 0)}
                <button style={{ marginLeft: '8px' }} onClick={() => managerReview(o.id, true)}>Approve</button>
                <button style={{ marginLeft: '8px' }} onClick={() => managerReview(o.id, false)}>Reject</button>
              </li>
            ))}
          </ul>
        </Section>
      )}

      {isStaff && (
        <Section title="Staff Execution Queue">
          <ul>
            {staffQueue.map((o) => (
              <li key={o.id}>
                {o.orderType} | {o.orderNumber} | Items: {o.items?.length}
                <button style={{ marginLeft: '8px' }} onClick={() => executeOrder(o)}>Execute</button>
              </li>
            ))}
          </ul>
        </Section>
      )}

      {showShipmentTracking && (
        <Section title="Shipment Tracking + Map View">
          <ul>
            {shipments.map((s) => (
              <li key={s.id}>
                {s.trackingNumber} | {s.status} | Order: {s.orderId} | Driver: {s.driverName || 'N/A'}
                {s.latitude != null && s.longitude != null && (
                  <button style={{ marginLeft: '8px' }} onClick={() => setMapShipment(s)}>View Map</button>
                )}
                <div className="form-grid" style={{ marginTop: '6px' }}>
                  <input
                    placeholder="Latitude"
                    value={trackInputs[s.id]?.latitude || ''}
                    onChange={(e) => setTrackInputs((p) => ({ ...p, [s.id]: { ...p[s.id], latitude: e.target.value } }))}
                  />
                  <input
                    placeholder="Longitude"
                    value={trackInputs[s.id]?.longitude || ''}
                    onChange={(e) => setTrackInputs((p) => ({ ...p, [s.id]: { ...p[s.id], longitude: e.target.value } }))}
                  />
                  <select
                    value={trackInputs[s.id]?.status || 'IN_TRANSIT'}
                    onChange={(e) => setTrackInputs((p) => ({ ...p, [s.id]: { ...p[s.id], status: e.target.value } }))}
                  >
                    <option value="IN_TRANSIT">In Transit</option>
                    <option value="DELIVERED">Delivered</option>
                    <option value="FAILED">Failed</option>
                  </select>
                  <button onClick={() => updateTracking(s.id)}>Update Tracking</button>
                  {isAdmin && s.status !== 'DELIVERED' && s.status !== 'CANCELLED' && (
                    <button onClick={() => cancelShipment(s.id)}>Cancel Shipment</button>
                  )}
                </div>
              </li>
            ))}
          </ul>
          {mapUrl && (
            <div style={{ marginTop: '10px' }}>
              <iframe
                title="Shipment Map"
                src={mapUrl}
                width="100%"
                height="250"
                style={{ border: 0, borderRadius: '8px' }}
                loading="lazy"
              />
              <p>
                <a href={`https://www.google.com/maps?q=${mapShipment.latitude},${mapShipment.longitude}`} target="_blank" rel="noreferrer">
                  Open in Google Maps
                </a>
              </p>
            </div>
          )}
        </Section>
      )}

      {isAdmin && view === 'home' && (
        <>
          <Section title="Warehouse Management">
            <form onSubmit={createWarehouse} className="form-grid">
              <input placeholder="Name" value={newWarehouse.name} onChange={(e) => setNewWarehouse((p) => ({ ...p, name: e.target.value }))} required />
              <input placeholder="Address" value={newWarehouse.address} onChange={(e) => setNewWarehouse((p) => ({ ...p, address: e.target.value }))} />
              <input type="number" placeholder="Capacity" value={newWarehouse.capacity} onChange={(e) => setNewWarehouse((p) => ({ ...p, capacity: e.target.value }))} required />
              <button>Create Warehouse</button>
            </form>
            <ul>
              {warehouses.map((w) => (
                <li key={w.id}>ID: {w.id} | {w.name} | Occupancy: {w.occupiedCapacity}/{w.capacity}</li>
              ))}
            </ul>
          </Section>

          <Section title="Warehouse Hierarchy (Zone -> Rack -> Bin)">
            <form onSubmit={createZone} className="form-grid">
              <input placeholder="Warehouse ID" value={zoneForm.warehouseId} onChange={(e) => setZoneForm((p) => ({ ...p, warehouseId: e.target.value }))} required />
              <input placeholder="Zone Name" value={zoneForm.name} onChange={(e) => setZoneForm((p) => ({ ...p, name: e.target.value }))} required />
              <button>Create Zone</button>
            </form>
            <form onSubmit={createRack} className="form-grid">
              <input placeholder="Zone ID" value={rackForm.zoneId} onChange={(e) => setRackForm((p) => ({ ...p, zoneId: e.target.value }))} required />
              <input placeholder="Rack Name" value={rackForm.name} onChange={(e) => setRackForm((p) => ({ ...p, name: e.target.value }))} required />
              <button>Create Rack</button>
            </form>
            <form onSubmit={createBin} className="form-grid">
              <input placeholder="Rack ID" value={binForm.rackId} onChange={(e) => setBinForm((p) => ({ ...p, rackId: e.target.value }))} required />
              <input placeholder="Bin Code" value={binForm.code} onChange={(e) => setBinForm((p) => ({ ...p, code: e.target.value }))} required />
              <input type="number" placeholder="Bin Capacity" value={binForm.capacity} onChange={(e) => setBinForm((p) => ({ ...p, capacity: e.target.value }))} required />
              <button>Create Bin</button>
            </form>

            <div className="form-grid">
              <label>View Warehouse Layout</label>
              <select
                value={selectedWarehouseId}
                onChange={(e) => {
                  setSelectedWarehouseId(e.target.value)
                  loadLayout(e.target.value)
                }}
              >
                {warehouses.map((w) => <option key={w.id} value={w.id}>{w.name} (ID {w.id})</option>)}
              </select>
            </div>

            {layout && (
              <ul>
                {layout.zones.map((z) => (
                  <li key={z.id}>
                    Zone {z.id}: {z.name}
                    <ul>
                      {z.racks.map((r) => (
                        <li key={r.id}>
                          Rack {r.id}: {r.name}
                          <ul>
                            {r.bins.map((b) => (
                              <li key={b.id}>Bin {b.id} ({b.code}) {b.occupiedCapacity}/{b.capacity}</li>
                            ))}
                          </ul>
                        </li>
                      ))}
                    </ul>
                  </li>
                ))}
              </ul>
            )}
          </Section>

          <Section title="Inventory Catalog">
            <form onSubmit={createInventoryItem} className="form-grid">
              <input placeholder="SKU" value={newItem.sku} onChange={(e) => setNewItem((p) => ({ ...p, sku: e.target.value }))} required />
              <input placeholder="Name" value={newItem.name} onChange={(e) => setNewItem((p) => ({ ...p, name: e.target.value }))} required />
              <input type="number" placeholder="Quantity" value={newItem.quantity} onChange={(e) => setNewItem((p) => ({ ...p, quantity: e.target.value }))} required />
              <input placeholder="Location Code" value={newItem.locationCode} onChange={(e) => setNewItem((p) => ({ ...p, locationCode: e.target.value }))} />
              <button>Add Item</button>
            </form>
          </Section>
        </>
      )}

      {isAdmin && view === 'inventory' && (
        <Section title="Inventory Catalog - Past Items">
          <ul>
            {inventory.map((i) => (
              <li key={i.id}>{i.sku} | {i.name} | Qty: {i.quantity} | Location: {i.locationCode || 'N/A'}</li>
            ))}
          </ul>
        </Section>
      )}
    </div>
  )
}
