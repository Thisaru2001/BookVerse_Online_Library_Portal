<%@ tag description="Status badge of a reservation. EXPIRED also ends a reservation whose book was collected, hence 'Closed'" pageEncoding="UTF-8" body-content="empty" %>
<%@ tag import="com.bookverse.model.ReservationStatus" %>
<%@ attribute name="status" required="true" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:statusBadge status="${status}" label="${status == ReservationStatus.EXPIRED.name() ? 'Closed' : ''}"/>
