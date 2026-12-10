import React, { useState, useEffect, useMemo, useRef } from "react"
import {
  UseFormRegister,
  FieldErrors,
  UseFormSetValue,
  Control,
  useWatch,
} from "react-hook-form"
import type {
  ProjectPutDto as ProjectFormData,
  ContractorPutDto as ContractorFormData,
} from "@client-api"
import { useContractorsSearch } from "../../../hooks/useContractorsSearch"
import { ContractorSearch } from "./contractor/ContractorSearch"
import { ContractorFormFields } from "./contractor/ContractorFormFields"
import { RecordStatusPills } from "../../shared/RecordStatusPills"

interface ContractorFormProps {
  register: UseFormRegister<ProjectFormData>
  errors: FieldErrors<ProjectFormData>
  control: Control<ProjectFormData>
  setValue: UseFormSetValue<ProjectFormData>
}

export const ContractorForm: React.FC<ContractorFormProps> = ({
  register,
  errors,
  control,
  setValue,
}) => {
  // Local UI state
  const [searchTerm, setSearchTerm] = useState("")

  // Form value
  const contractor = useWatch({
    control,
    name: "contractor",
  }) as Partial<ContractorFormData> | undefined

  // Baseline snapshots (captured once, then updated on select/create)
  // So that we can detect changes and reset the form state accordingly
  const baselineContractorRef = useRef<Partial<ContractorFormData> | null>(null)
  const originalIdRef = useRef<number | null>(null)

  // Search + options (exclude current id)
  const { contractors: searchResults, loading } = useContractorsSearch({
    query: searchTerm,
    size: 10,
  })

  // Capture initial baseline from the form's default values (first time the component has any data)
  const hasAnyContractorBits =
    !!contractor?.id ||
    !!contractor?.name ||
    !!contractor?.addr1 ||
    !!contractor?.city ||
    !!contractor?.state

  useEffect(() => {
    if (baselineContractorRef.current === null && hasAnyContractorBits) {
      baselineContractorRef.current = { ...contractor }
      originalIdRef.current = contractor?.id ?? null
    }
  }, [hasAnyContractorBits, contractor])

  // Show form when there's something to show
  const showContractorForm = !!contractor && hasAnyContractorBits

  // Transform search results for ComboBox (exclude current contractor)
  const contractorOptions = useMemo(
    () =>
      searchResults
        .filter((c) => c.id !== (contractor?.id ?? null))
        .map((c) => ({
          value: c.id!,
          label: c.name,
          subLabels: [
            { key: "Location", value: `${c.city}, ${c.state}` },
            ...(c.phone ? [{ key: "Phone", value: c.phone }] : []),
          ],
        })),
    [searchResults, contractor?.id]
  )

  // Handlers
  const handleSearchChange = (value: string) => setSearchTerm(value)

  const applyExistingContractorById = (contractorId: number) => {
    const c = searchResults.find((r) => r.id === contractorId)
    if (!c) return

    setValue("contractor.id", c.id ?? null)
    setValue("contractor.name", c.name ?? "")
    setValue("contractor.addr1", c.addr1 ?? "")
    setValue("contractor.addr2", c.addr2 ?? "")
    setValue("contractor.city", c.city ?? "")
    setValue("contractor.state", c.state ?? "")
    setValue("contractor.zip", c.zip ?? "")
    setValue("contractor.phone", c.phone ?? "")
    setValue("contractor.active", c.active ?? true)

    // New baseline: selected contractor
    baselineContractorRef.current = { ...c }
    setSearchTerm("")
  }

  const createNewContractor = () => {
    setValue("contractor.id", undefined, { shouldDirty: false })
    setValue("contractor.name", searchTerm.trim(), { shouldDirty: true })
    setValue("contractor.addr1", "", { shouldDirty: false })
    setValue("contractor.addr2", "", { shouldDirty: false })
    setValue("contractor.city", "", { shouldDirty: false })
    setValue("contractor.state", "", { shouldDirty: false })
    setValue("contractor.zip", "", { shouldDirty: false })
    setValue("contractor.phone", "", { shouldDirty: false })
    setValue("contractor.active", true, { shouldDirty: false })

    // Brand-new: baseline is blank so resetting will clear the form
    baselineContractorRef.current = {
      id: undefined,
      name: "",
      addr1: "",
      addr2: "",
      city: "",
      state: "",
      zip: "",
      phone: "",
      active: true,
    }
    originalIdRef.current = null
    setSearchTerm("")
  }

  const clearContractor = () => {
    setValue("contractor", undefined)
    baselineContractorRef.current = null
    originalIdRef.current = null
    setSearchTerm("")
  }

  const resetToBaseline = () => {
    const b = baselineContractorRef.current
    if (!b) {
      clearContractor()
      return
    }

    setValue("contractor.id", b.id)
    setValue("contractor.name", b.name ?? "")
    setValue("contractor.addr1", b.addr1 ?? "")
    setValue("contractor.addr2", b.addr2 ?? "")
    setValue("contractor.city", b.city ?? "")
    setValue("contractor.state", b.state ?? "")
    setValue("contractor.zip", b.zip ?? "")
    setValue("contractor.phone", b.phone ?? "")
    setValue("contractor.active", b.active ?? true)
  }

  // Edits & status
  const editableContractorFields = [
    "name",
    "addr1",
    "addr2",
    "city",
    "state",
    "zip",
    "phone",
    "active",
  ] as const
  const baselineContractor = baselineContractorRef.current

  const hasFieldEdits =
    !!baselineContractor &&
    !!contractor &&
    editableContractorFields.some(
      (key) => (contractor[key] ?? "") !== (baselineContractor[key] ?? "")
    )

  const id = contractor?.id ?? null
  const originalContractorId = originalIdRef.current
  const isNew = !id
  const isExistingContractor =
    !!originalContractorId && id === originalContractorId
  const isNewToProject = !!id && !originalContractorId

  const hasChanges = (isExistingContractor || isNewToProject) && hasFieldEdits

  return (
    <div className="bg-page relative rounded-lg p-4">
      <RecordStatusPills
        isNew={isNew}
        isNewToProject={isNewToProject}
        hasChanges={hasChanges}
        showPills={showContractorForm}
      />

      {!showContractorForm ? (
        <ContractorSearch
          searchTerm={searchTerm}
          onSearchTermChange={handleSearchChange}
          selectedContractorId={contractor?.id ?? null}
          onSelectContractor={applyExistingContractorById}
          options={contractorOptions}
          isLoading={loading}
          onCreateNew={createNewContractor}
        />
      ) : (
        <>
          <ContractorFormFields
            register={register}
            errors={errors}
            hasChanges={hasChanges}
            onReset={resetToBaseline}
            onClear={clearContractor}
          />
        </>
      )}
    </div>
  )
}
