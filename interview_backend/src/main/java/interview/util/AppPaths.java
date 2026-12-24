package interview.util;

import java.nio.file.Paths;

/**
 * 应用数据目录解析。
 * <p>
 * 图片存储目录默认取 {@code app.data-dir} 系统属性（或环境变量 {@code APP_DATA_DIR}）；
 * 都未指定时，Windows 上回退到历史路径 {@code D:/interview_images}，其他系统回退到
 * 工作目录下的 {@code data}（服务器上通过 systemd 传入 app.data-dir）。
 */
public final class AppPaths {

    private AppPaths() {
    }

    /** 数据根目录 */
    public static final String DATA_DIR = resolveDataDir();

    /** 表情图片存储目录（face_images2），与数据库里保存的路径保持一致 */
    public static final String FACE_IMAGES_DIR = Paths.get(DATA_DIR, "face_images2").toString();

    /** 上传文件根目录（头像、Logo、营业执照、简历照片等） */
    public static final String UPLOAD_DIR = resolveUploadDir();

    private static String resolveUploadDir() {
        String prop = System.getProperty("app.upload-dir");
        if (prop == null || prop.isBlank()) {
            prop = System.getenv("APP_UPLOAD_DIR");
        }
        if (prop == null || prop.isBlank()) {
            // 默认保持与历史行为一致：相对工作目录的 interview_backend/uploads
            prop = "interview_backend/uploads";
        }
        return Paths.get(prop).toAbsolutePath().normalize().toString();
    }

    /** 上传文件下的子目录绝对路径 */
    public static String uploadPath(String subDir) {
        return Paths.get(UPLOAD_DIR, subDir).toString();
    }

    private static String resolveDataDir() {
        String prop = System.getProperty("app.data-dir");
        if (prop == null || prop.isBlank()) {
            prop = System.getenv("APP_DATA_DIR");
        }
        if (prop == null || prop.isBlank()) {
            prop = isWindows() ? "D:/interview_images" : "data";
        }
        return Paths.get(prop).toAbsolutePath().normalize().toString();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().startsWith("windows");
    }
}
