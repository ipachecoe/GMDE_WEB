package com.liverpool.fourpl.log;

import java.io.IOException;
//import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class LoggerFactory {
private static LoggerFactory instance;
	
	/** Variable que guarda el valor handler. */
	private Handler handler;

	/**
	 * Constructor de la clase LoggerFactory.
	 *
	 * @param fileName El file name
	 * @param limit El limit
	 * @param count El count
	 */
	private LoggerFactory(final String fileName, final int limit, final int count) {
		try {
			handler = new FileHandler(fileName, limit, count);			
			handler.setFormatter(new SimpleFormatter());
			handler.setLevel(Level.ALL);
		} catch (SecurityException e) {
			System.out.println("Existen problemas al crear los archivos de log: " + fileName);
			e.printStackTrace();
		} catch (IOException e) {
			System.out.println("Existen problemas al crear los archivos de log: " + fileName);
			e.printStackTrace();
		} 
	}
	
	/**
	 * Funcion para  'Configure'. Esta funcion sirve para
	 *
	 * @param fileName El file name
	 * @param limit El limit
	 * @param count El count
	 */
	public static void configure(final String fileName, final int limit, final int count) {
		instance = new LoggerFactory(fileName, limit, count);
	}
	
	/**
	 * Obtiene una instancia de LoggerFactory.
	 *
	 * @return instancia de LoggerFactory
	 */
	public static LoggerFactory getInstance() {
		return instance;
	}
	
	/**
	 * Obtiene el valor de la variable Logger.
	 *
	 * @param clazz El clazz
	 * @return El valor de la variable Logger
	 */
	public Logger getLogger(String clazz) {
		Logger logger = Logger.getLogger(clazz);
		logger.addHandler(handler);
		return logger;
	}
	
	/**
	 * Funcion para  'Close'. Esta funcion sirve para
	 */
	public void close() {
		if(handler != null) {
			handler.close();
		}
	}
}
