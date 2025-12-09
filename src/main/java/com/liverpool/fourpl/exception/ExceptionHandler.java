package com.liverpool.fourpl.exception;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.ExceptionHolder;
import com.opensymphony.xwork2.interceptor.ExceptionMappingInterceptor;

public class ExceptionHandler extends ExceptionMappingInterceptor{

	private static final long serialVersionUID = -3660258822141917508L;
	/** El log. */
//	private static Logger log = LoggerFactory.getInstance().getLogger(ExceptionHandler.class.getName());

	protected void publishException(ActionInvocation invocation,
			ExceptionHolder exceptionHolder) {
		super.publishException(invocation, exceptionHolder);
		final String exceptionStack = exceptionHolder.getExceptionStack();
		try {
//			log.logp(Level.SEVERE, this.getClass().toString(),
//					"publishException()", "ERROR >>>> "
//							+ exceptionStack);

		} catch (Exception e) {
		    e.printStackTrace();
//			log.logp(Level.SEVERE, this.getClass().toString(),
//					"publishException()", "ERROR >>>> "
//							+ exceptionStack);
		}

		
	}
}
