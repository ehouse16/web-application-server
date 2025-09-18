package webserver;

import model.User;
import util.HttpRequestUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class UserRequestParser {

    public static User createUserFromParams(Map<String, String> params) {
        return createUser(params);

    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    public static User parseBody(String body) {
        Map<String, String> params = HttpRequestUtils.parseQueryString(body);

        return createUser(params);
    }

    private static User createUser(Map<String, String> params) {
        String userId = decode(params.getOrDefault("userId", ""));
        String name = decode(params.getOrDefault("name", ""));
        String password = decode(params.getOrDefault("password", ""));
        String email = decode(params.getOrDefault("email", ""));

        return new User(userId, name, password, email);
    }

    public static Map<String, String> getParams(String body){
        return HttpRequestUtils.parseQueryString(body);
    }
}