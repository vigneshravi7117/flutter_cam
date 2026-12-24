// Copyright 2026 APMEX
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package io.flutter.plugins.camera;

import static org.mockito.Mockito.*;

import org.junit.Test;

public class OnceResultTest {
  @Test
  @SuppressWarnings("unchecked")
  public void successThenCloseOnlyRepliesOnce() {
    Messages.Result<String> delegate = mock(Messages.Result.class);
    OnceResult<String> result = new OnceResult<>(delegate);
    result.success("photo.jpg");
    result.error(new RuntimeException("closed"));
    result.success("duplicate.jpg");
    verify(delegate).success("photo.jpg");
    verifyNoMoreInteractions(delegate);
  }

  @Test
  @SuppressWarnings("unchecked")
  public void closeThenLateImageOnlyRepliesOnce() {
    Messages.Result<String> delegate = mock(Messages.Result.class);
    OnceResult<String> result = new OnceResult<>(delegate);
    RuntimeException closed = new RuntimeException("closed");
    result.error(closed);
    result.success("late.jpg");
    result.error(closed);
    verify(delegate).error(closed);
    verifyNoMoreInteractions(delegate);
  }
}
