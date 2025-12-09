<%@ taglib prefix="s" uri="/struts-tags" %>

<div>
<h1>Ocurri&oacute; un Error</h1>
<hr/><br><br>
Error: <s:property value="exception"/><br><br>
Stack Trace: <br>
<s:property value="exceptionStack"/>		
</div>