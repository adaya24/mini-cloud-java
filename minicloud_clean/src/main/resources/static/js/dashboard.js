// ── Dashboard ──────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', async () => {
  await loadDashboard();
  setInterval(loadDashboard, 30000);
});

async function loadDashboard() {
  try {
    const data = await API.get('/dashboard/summary');

    // EC2
    const ec2 = data.ec2 || {};
    setText('ec2Total', ec2.total ?? '—');
    setText('ec2Running', (ec2.running ?? 0) + ' running');

    // S3
    const s3 = data.s3 || {};
    setText('s3Buckets', s3.bucketCount ?? '—');
    setText('s3Objects', Utils.formatBytes(s3.totalSizeBytes || 0) + ' used');

    // RDS
    const rds = data.rds || {};
    setText('rdsTotal', rds.total ?? '—');
    setText('rdsAvail', (rds.available ?? 0) + ' available');

    // Networking
    const net = data.networking || {};
    setText('vpcTotal', net.vpcs ?? '—');
    setText('subnetTotal', (net.subnets ?? 0) + ' subnets');

    // IAM
    const iam = data.iam || {};
    setText('iamUsers', iam.totalUsers ?? '—');
    setText('iamActive', (iam.activeUsers ?? 0) + ' active');

    // Service Table
    const tbody = document.getElementById('serviceTable');
    if (tbody) {
      tbody.innerHTML = [
        row('Amazon EC2',    ec2.running > 0 ? 'Operational' : 'Idle',        'us-east-1', ec2.total + ' instances'),
        row('Amazon S3',     s3.bucketCount > 0 ? 'Operational' : 'Idle',     'Global',    s3.bucketCount + ' buckets'),
        row('Amazon RDS',    rds.available > 0 ? 'Operational' : 'Idle',      'us-east-1', rds.total + ' databases'),
        row('VPC Networking',net.vpcs > 0 ? 'Operational' : 'Idle',           'us-east-1', net.vpcs + ' VPCs'),
        row('IAM',           iam.activeUsers > 0 ? 'Operational' : 'Idle',    'Global',    iam.totalUsers + ' users'),
      ].join('');
    }
  } catch (e) {
    console.error('Dashboard load error:', e);
  }
}

function row(service, status, region, resources) {
  const color = status === 'Operational' ? 'var(--green)' : 'var(--text-muted)';
  const dot = `<span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:${color};margin-right:6px;"></span>`;
  return `<tr>
    <td><strong>${service}</strong></td>
    <td>${dot}${status}</td>
    <td><code>${region}</code></td>
    <td>${resources}</td>
  </tr>`;
}

function setText(id, val) {
  const el = document.getElementById(id);
  if (el) el.textContent = val;
}
