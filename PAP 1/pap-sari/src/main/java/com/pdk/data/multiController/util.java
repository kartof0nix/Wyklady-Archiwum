package com.pdk.data.multiController;

import java.util.List;
import java.util.Optional;

public class util {
    public static <S> Optional<S> mergeOptionals(List<Optional<? extends S>> optionals) {
    for (Optional<? extends S> optional : optionals) {
        if (optional.isPresent()) {
            return Optional.of(optional.get());
        }
    }
    return Optional.empty();
}
}
