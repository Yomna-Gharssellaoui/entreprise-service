export function getTenantId(): string {
  try {
    const token = localStorage.getItem('token');
    if (!token || token.split('.').length < 3) return '';
    const payload = JSON.parse(atob(token.split('.')[1]));
    // try common field names used in JWT payloads across the services
    return payload.tenantId
      || payload.tenant_id
      || payload.defaultTenantId
      || payload.sub
      || '';
  } catch {
    return '';
  }
}
