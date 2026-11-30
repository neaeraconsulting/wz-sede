import React, { useEffect } from "react"
import { render, waitFor, act } from "@testing-library/react"
import { afterEach, describe, expect, it, vi } from "vitest"
import { useRemoteData } from "../../hooks/useRemoteData"

type RemoteOptions = { enabled?: boolean }

function renderUseRemote<T>(
  fetcher: (signal: AbortSignal) => Promise<T>,
  options?: RemoteOptions
) {
  let current: ReturnType<typeof useRemoteData<T>> | undefined

  const Wrapper: React.FC = () => {
    const hook = useRemoteData(fetcher, options)
    useEffect(() => {
      current = hook
    }, [hook])
    return null
  }

  render(<Wrapper />)

  const getState = () => {
    if (!current) throw new Error("hook not initialized")
    return current
  }

  const wait = async (pred: (r: ReturnType<typeof getState>) => boolean) => {
    await waitFor(() => {
      const s = getState()
      if (!pred(s)) throw new Error("not yet")
    })
    return getState()
  }

  const settled = () => wait((r) => r.loading === false)

  return { getState, wait, settled }
}

function deferred<T>() {
  let resolve!: (v: T) => void
  let reject!: (e?: unknown) => void
  const promise = new Promise<T>((res, rej) => {
    resolve = res
    reject = rej
  })
  return { promise, resolve, reject }
}

describe("useRemoteData hook", () => {
  afterEach(() => vi.restoreAllMocks())

  it("success: sets data and clears loading", async () => {
    const fake = { id: 1 }
    const fetcher = vi.fn(async () => fake)
    const { settled, getState } = renderUseRemote(fetcher)

    await settled()
    expect(fetcher).toHaveBeenCalledOnce()
    expect(getState()).toMatchObject({
      data: fake,
      loading: false,
      error: null,
    })
  })

  it("error: captures exception and leaves data undefined", async () => {
    const err = new Error("boom")
    const fetcher = vi.fn(async () => {
      throw err
    })
    const { settled, getState } = renderUseRemote(fetcher)

    await settled()
    expect(getState().loading).toBe(false)
    expect(getState().error).toEqual(err)
    expect(getState().data).toBeUndefined()
  })

  it("enabled=false: does not call fetcher and keeps data undefined", async () => {
    const fetcher = vi.fn(async () => ({ v: 1 }))
    const { settled, getState } = renderUseRemote(fetcher, { enabled: false })

    await settled()
    expect(fetcher).not.toHaveBeenCalled()
    expect(getState()).toMatchObject({
      data: undefined,
      loading: false,
      error: null,
    })
  })

  it("while loading, data is undefined; after settle, data is set", async () => {
    const fetcher = vi.fn(async () => ({ v: 123 }))
    const { getState, settled } = renderUseRemote(fetcher)

    // Immediately after mount, before settle:
    expect(getState().data).toBeUndefined()

    await settled()
    expect(getState().data).toEqual({ v: 123 })
  })

  it("latest wins: ignores out-of-order result", async () => {
    const slow = deferred<{ tag: string }>()
    const fast = deferred<{ tag: string }>()
    let call = 0
    const fetcher = vi.fn(async () =>
      ++call === 1 ? slow.promise : fast.promise
    )

    const { getState, wait, settled } = renderUseRemote(fetcher)

    // first request started on mount
    await wait((r) => r.loading === true)

    // second request
    const refetchPromise = getState().refetch()
    fast.resolve({ tag: "fast" })

    await settled()
    expect(getState().data).toEqual({ tag: "fast" })
    expect(getState().error).toBeNull()

    // late resolution from the first call should be ignored
    slow.resolve({ tag: "slow" })
    await new Promise((r) => setTimeout(r, 0))
    expect(getState().data).toEqual({ tag: "fast" })

    await refetchPromise
  })

  it("reset cancels in-flight and restores data to undefined", async () => {
    const slow = deferred<number>()
    const fetcher = vi.fn(async () => slow.promise)
    const { getState, wait, settled } = renderUseRemote(fetcher)

    await wait((r) => r.loading === true)
    act(() => {
      getState().reset()
    })

    await settled()
    expect(getState()).toMatchObject({
      data: undefined,
      loading: false,
      error: null,
    })
  })

  it("ignores stale rejection from an older request", async () => {
    const slow = deferred<{ tag: string }>()
    const fast = deferred<{ tag: string }>()
    let call = 0
    const fetcher = vi.fn(async () =>
      ++call === 1 ? slow.promise : fast.promise
    )

    const { getState, wait, settled } = renderUseRemote(fetcher)

    // First request (slow) started
    await wait((r) => r.loading === true)

    // Start second request, resolve it first
    const refetchPromise = getState().refetch()
    fast.resolve({ tag: "fast" })
    await settled()

    // Now the stale (first) request rejects — should be ignored
    slow.reject(new Error("late boom"))
    await new Promise((r) => setTimeout(r, 0))

    expect(getState().data).toEqual({ tag: "fast" })
    expect(getState().error).toBeNull()
    await refetchPromise
  })

  it("treats AbortError as non-error (no error set, data unchanged)", async () => {
    // A fetcher that rejects with AbortError when aborted
    const fetcher = vi.fn((_signal: AbortSignal) => {
      return new Promise<unknown>((_res, rej) => {
        const onAbort = () => rej(new DOMException("Aborted", "AbortError"))
        _signal.addEventListener("abort", onAbort, { once: true })
      })
    })

    const { getState, wait, settled } = renderUseRemote(fetcher)

    // In-flight
    await wait((r) => r.loading === true)

    // Abort via reset (could also trigger a new refetch)
    act(() => {
      getState().reset()
    })

    await settled()
    expect(getState().loading).toBe(false)
    expect(getState().error).toBeNull()
    expect(getState().data).toBeUndefined()
  })

  it("wraps non-Error rejections as 'Unknown error'", async () => {
    const fetcher = vi.fn(async () => {
      throw "nope"
    })

    const { settled, getState } = renderUseRemote(fetcher)

    await settled()
    expect(getState().loading).toBe(false)
    expect(getState().error).toBeInstanceOf(Error)
    expect(getState().error?.message).toBe("Unknown error")
    expect(getState().data).toBeUndefined()
  })
})
