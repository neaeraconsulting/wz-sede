
package com.wydot.message_generator.accessors.cwz;

import com.wydot.message_generator.models.wz.cwz.CwzFeedWrapper;

public interface CwzRepository {
    void insert(CwzFeedWrapper item);

    CwzFeedWrapper findLatestByRoadEventId(Long roadEventId);
}