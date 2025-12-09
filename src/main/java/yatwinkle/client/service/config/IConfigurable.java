package yatwinkle.client.service.config;

import com.typesafe.config.Config;

public interface IConfigurable {

    String getName();

    void load(Config config);

    Object save();
}