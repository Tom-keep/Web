package s0001.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class PasswordUtil {
    //此处询问AI使用安全性更高的随机生成数
    public static final SecureRandom RANDOM = new SecureRandom();
    //迭代次数
    private static final int ITERATIONS = 600000;
    //长度
    private static final int SALT_BYTES = 16;
    //最终长度
    private static final int KEY_BITS = 256;
    //前缀
    private static final String PREFIX = "pbkdf2-sha256$" + ITERATIONS + "$";

    private PasswordUtil() {}


    //加密密码并写入数据库
    public static String hash(String password){
        //判断密码是否为空
        if (password == null || password.isEmpty()){
            throw new IllegalArgumentException("密码不能为空");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] result = derive(password, salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return PREFIX + encoder.encodeToString(salt) + "$" +encoder.encodeToString(result);
    }

    //密码匹配
    public static boolean matches(String password, String stored) {
        if (password == null || password.isEmpty() || stored == null
                || !stored.startsWith(PREFIX)) {
            return false;
        }
        String[] fields = stored.substring(PREFIX.length()).split("\\$", -1);
        if (fields.length != 2 || fields[0].length() != 24 || fields[1].length() != 44) {
            return false;
        }
        byte[] salt;
        byte[] expected;
        try {
            salt = Base64.getDecoder().decode(fields[0]);
            expected = Base64.getDecoder().decode(fields[1]);
        } catch (IllegalArgumentException malformed) {
            return false;
        }
        if (salt.length != SALT_BYTES || expected.length != KEY_BITS / 8) {
            return false;
        }
        return MessageDigest.isEqual(expected, derive(password, salt));
    }


    private static byte[] derive(String password, byte[] salt) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, ITERATIONS, KEY_BITS);
        Arrays.fill(chars, '\0');
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("当前 JDK 无法执行 PBKDF2WithHmacSHA256", e);
        } finally {
            spec.clearPassword();
        }
    }
}
