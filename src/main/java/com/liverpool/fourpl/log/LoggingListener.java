package com.liverpool.fourpl.log;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class LoggingListener implements ServletContextListener { 
	
	/* (non-Javadoc)
	 * @see javax.servlet.ServletContextListener#contextDestroyed(javax.servlet.ServletContextEvent)
	 */
	public void contextDestroyed(ServletContextEvent servletContextEvent) {
		LoggerFactory.getInstance().close();
	}

	/* (non-Javadoc)
	 * @see javax.servlet.ServletContextListener#contextInitialized(javax.servlet.ServletContextEvent)
	 * Se inicializa el log con los parametros definidos en el archivo WEB-INF
	 */
	public void contextInitialized(ServletContextEvent servletContextEvent) {
		System.out.println("LoggingListener.contextInitialized");
		ServletContext context = servletContextEvent.getServletContext();
		String pattern = context.getInitParameter("LOG_PATTERN");
		String limit = context.getInitParameter("LOG_LIMIT");
		String count = context.getInitParameter("LOG_COUNT");
		LoggerFactory.configure(pattern, Integer.parseInt(limit),  Integer.parseInt(count));
		Logger logger = LoggerFactory.getInstance().getLogger(LoggingListener.class.getName());
		logger.logp(Level.INFO, this.getClass().getName(), "contextInitialized", 
			"El sistema de logging se ha iniciado correctamente.");
	}
}
