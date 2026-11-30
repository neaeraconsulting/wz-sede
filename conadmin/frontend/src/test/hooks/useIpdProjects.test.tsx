import { afterEach, describe, expect, it, test, vi } from "vitest"
import {
  IpdProjectControllerApi as IpdApi,
  PagedModelIpdProjectDbo as PageIpdProjectDbo,
} from "@client-api"
import { UseIpdParams, useIpdProjects } from "../../hooks/useIpdProjects"
import { renderHookWithProviders } from "../test-utils"
import { waitFor } from "@testing-library/react"

describe("useIpdProjects", () => {
  const defaultParams: UseIpdParams = {
    pageIndex: 0,
    pageSize: 10,
    sorting: [],
    filter: "",
  }

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it("turns off loading and returns data on success", async () => {
    const fake = {
      content: [{ id: 1, projectName: "Foo" }],
      page: {
        totalPages: 1,
        totalElements: 1,
      },
    }
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockResolvedValue(fake)

    const { result } = renderHookWithProviders(() =>
      useIpdProjects(defaultParams)
    )

    await waitFor(() => expect(result.current.loading).toBe(false))

    expect(result.current.error).toBeNull()
    expect(result.current.data).toEqual(fake.content)
    expect(result.current.totalPages).toBe(fake.page.totalPages)
    expect(result.current.totalCount).toBe(fake.page.totalElements)
  })

  it("captures errors from the API", async () => {
    vi.spyOn(IpdApi.prototype, "listIpdProjects").mockRejectedValue(
      new Error("oops")
    )

    const { result } = renderHookWithProviders(() =>
      useIpdProjects(defaultParams)
    )

    await waitFor(() => expect(result.current.loading).toBe(false))

    expect(result.current.error).toEqual(new Error("oops"))
    expect(result.current.data).toEqual([])
    expect(result.current.totalPages).toBe(0)
    expect(result.current.totalCount).toBe(0)
  })

  type Case = {
    name: string
    params: UseIpdParams
    fake: PageIpdProjectDbo
    expectedData: PageIpdProjectDbo["content"]
    expectedPages: number
    expectedCount: number
  }

  const cases: Case[] = [
    {
      name: "pageIndex in-range",
      params: { ...defaultParams, pageIndex: 0 },
      fake: {
        content: [{ id: 1, projectName: "InRange" }],
        page: {
          totalPages: 3,
          totalElements: 1,
        },
      } as PageIpdProjectDbo,
      expectedData: [{ id: 1, projectName: "InRange" }],
      expectedPages: 3,
      expectedCount: 1,
    },
    {
      name: "pageIndex out-of-range",
      params: { ...defaultParams, pageIndex: 5 },
      fake: {
        content: [{ id: 1, projectName: "Dummy" }],
        page: {
          totalPages: 1,
          totalElements: 42,
        },
      } as PageIpdProjectDbo,
      expectedData: [],
      expectedPages: 1,
      expectedCount: 42,
    },
  ]

  test.each(cases)(
    "returns as expected for $name",
    async ({ params, fake, expectedData, expectedPages, expectedCount }) => {
      vi.spyOn(IpdApi.prototype, "listIpdProjects").mockResolvedValue(fake)
      const { result } = renderHookWithProviders(() => useIpdProjects(params))

      await waitFor(() => expect(result.current.loading).toBe(false))

      expect(result.current).toMatchObject({
        data: expectedData,
        totalPages: expectedPages,
        totalCount: expectedCount,
      })
    }
  )
})
