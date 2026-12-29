package com.ssmth.dpis.common.util;

import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ssmth.dpis.common.exception.DecryptException;
import com.ssmth.dpis.common.exception.EncryptException;

public class EncryptAndDecryptUtils {
	
	private static final Logger logger = LoggerFactory.getLogger(EncryptAndDecryptUtils.class);
	
   /* public static void main(String[] args) throws Exception {
	    String res = encrypt("Welcome@27");
	    logger.info("Encrypted Password :: {}", res);
	    logger.info("Decrypted Password :: {}", decrypt(res));
	}*/

	private static final String SECRET_KEY = "ssmthdpis1552022";
	private static final String INIT_VECTOR = "ssmthdpis1552022";
	
	private EncryptAndDecryptUtils() {
		
	}
	
	public static String encrypt(String message) throws Exception {
	    if (message == null) {
	        throw new EncryptException("Cannot encrypt null message");
	    }
	    
	    logger.info("EncryptAndDecryptUtils - encrypt() started {}",message);
	    
	    String encryptedText = null;
	    try {
	        IvParameterSpec ivParamSpec = new IvParameterSpec(INIT_VECTOR.getBytes("UTF-8"));
	        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");
	        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
	        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParamSpec);
	        byte[] encrypted = cipher.doFinal(message.getBytes("UTF-8"));
	        encryptedText = Base64.getEncoder().encodeToString(encrypted);
	    } catch (Exception e) {
	        throw new EncryptException(e.getMessage());
	    }
	    return encryptedText;
	}


	
	public static String decrypt(String message)throws Exception {
		if (message == null) {
	        throw new DecryptException("Cannot decrypt null message");
	    }
		String decryptedText = null;
		try {
			IvParameterSpec ivParamSpec = new IvParameterSpec(INIT_VECTOR.getBytes());
			SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParamSpec);
			byte[] decodedMsg = Base64.getDecoder().decode(message);
			byte[] decrypted = cipher.doFinal(decodedMsg);
			decryptedText = new String(decrypted);
		} catch (Exception e) {
			throw new DecryptException(e.getMessage());
		}
		return decryptedText;
	}
	
	
	
}
