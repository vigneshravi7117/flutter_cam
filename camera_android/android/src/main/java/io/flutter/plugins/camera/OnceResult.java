// Copyright 2026 APMEX
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package io.flutter.plugins.camera;

import androidx.annotation.NonNull;
import java.util.concurrent.atomic.AtomicBoolean;

/** A pending photo may be completed by file saving or camera closure, never both. */
final class OnceResult<T> implements Messages.Result<T> {
  private final Messages.Result<T> delegate;
  private final AtomicBoolean completed = new AtomicBoolean();

  OnceResult(Messages.Result<T> delegate) {
    this.delegate = delegate;
  }

  @Override
  public void success(@NonNull T value) {
    if (completed.compareAndSet(false, true)) delegate.success(value);
  }

  @Override
  public void error(@NonNull Throwable error) {
    if (completed.compareAndSet(false, true)) delegate.error(error);
  }
}
