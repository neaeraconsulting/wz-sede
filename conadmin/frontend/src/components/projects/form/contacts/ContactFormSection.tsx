import React, { useEffect, useMemo, useRef, useState } from "react"
import {
  Control,
  UseFormRegister,
  FieldErrors,
  UseFormSetValue,
  useWatch,
} from "react-hook-form"
import { TbRefresh } from "react-icons/tb"
import { Button } from "../../../shared/Button"
import FloatingLabelSelect from "../../../shared/forms/FloatingLabelSelect"
import type {
  ProjectPutDto as ProjectFormData,
  ContactPutDto,
  ContactTypeDto,
} from "@client-api"
import type { ComboBoxOption } from "../../../shared/forms/combo-box/types"
import { useContactsSearch } from "../../../../hooks/useContactsSearch"
import { ContactSearch } from "./ContactSearch"
import { ContactFormFields } from "./ContactFormFields"
import { parseFreeformContact } from "../../../../utils/contactParsing"
import { RecordStatusPills } from "../../../shared/RecordStatusPills"

interface ContactFormSectionProps {
  fieldId: string
  idx: number
  control: Control<ProjectFormData>
  register: UseFormRegister<ProjectFormData>
  contactErrors: FieldErrors<ProjectFormData>["contacts"]
  contactTypeOptions: Array<{ value: number; label: string }>
  setValue: UseFormSetValue<ProjectFormData>
  onRemove: () => void
}

export const ContactFormSection: React.FC<ContactFormSectionProps> = ({
  fieldId,
  idx,
  control,
  register,
  contactErrors,
  contactTypeOptions,
  setValue,
  onRemove,
}) => {
  // Local UI state
  const [searchTerm, setSearchTerm] = useState("")

  // Form slices
  const contact = useWatch({
    control,
    name: `contacts.${idx}.contact`,
  }) as Partial<ContactPutDto> | undefined

  const contactType = useWatch({
    control,
    name: `contacts.${idx}.contactType`,
  }) as ContactTypeDto | undefined

  const typeId = contactType?.id ?? null

  // Baseline snapshots (captured once per row, then updated on select/create)
  // So that we can detect changes and reset the form state accordingly
  const baselineContactRef = useRef<Partial<ContactPutDto> | null>(null)
  const baselineTypeIdRef = useRef<number | null>(null)
  const originalIdRef = useRef<number | null>(null)

  // Reset snapshots when the field row identity changes
  useEffect(() => {
    baselineContactRef.current = null
    baselineTypeIdRef.current = null
    originalIdRef.current = null
    setSearchTerm("")
  }, [fieldId])

  // Capture initial baseline from the form's default values (first time the row has any data)
  const hasAnyContactBits =
    !!contact?.id ||
    !!contact?.firstName ||
    !!contact?.lastName ||
    !!contact?.email ||
    !!contact?.phone

  useEffect(() => {
    if (baselineContactRef.current === null && hasAnyContactBits) {
      baselineContactRef.current = { ...contact }
      baselineTypeIdRef.current = typeId
      originalIdRef.current = contact?.id ?? null
    }
  }, [hasAnyContactBits, contact, typeId])

  // Show form when there’s something to show
  const showContactForm = !!contact && hasAnyContactBits

  // Search + options (exclude current id)
  const { contacts: searchResults, loading } = useContactsSearch({
    query: searchTerm,
    size: 10,
  })

  const contactOptions: ComboBoxOption<number>[] = useMemo(
    () =>
      searchResults
        .filter((c) => c.id !== (contact?.id ?? null))
        .map((c) => ({
          value: c.id!,
          label: `${c.firstName ?? ""} ${c.lastName ?? ""}`.trim(),
          subLabels: [
            ...(c.email ? [{ key: "Email", value: c.email }] : []),
            ...(c.phone ? [{ key: "Phone", value: c.phone }] : []),
          ],
        })),
    [searchResults, contact?.id]
  )

  // Handlers
  const handleSearchChange = (value: string) => setSearchTerm(value)

  const applyExistingContactById = (contactId: number) => {
    const c = searchResults.find((r) => r.id === contactId)
    if (!c) return

    setValue(`contacts.${idx}.contact.id`, c.id ?? null)
    setValue(`contacts.${idx}.contact.firstName`, c.firstName ?? "")
    setValue(`contacts.${idx}.contact.lastName`, c.lastName ?? "")
    setValue(`contacts.${idx}.contact.email`, c.email ?? "")
    setValue(`contacts.${idx}.contact.phone`, c.phone ?? "")

    // New baseline: selected person + no type yet (so type edits start clean)
    baselineContactRef.current = { ...c }
    baselineTypeIdRef.current = null
    setSearchTerm("")
  }

  const createNewContact = () => {
    const { firstName, lastName, email, phone } = parseFreeformContact(
      searchTerm.trim()
    )

    setValue(`contacts.${idx}.contact.id`, undefined, { shouldDirty: false })
    setValue(`contacts.${idx}.contact.firstName`, firstName, {
      shouldDirty: true,
    })
    setValue(`contacts.${idx}.contact.lastName`, lastName, {
      shouldDirty: true,
    })
    setValue(`contacts.${idx}.contact.email`, email, { shouldDirty: true })
    setValue(`contacts.${idx}.contact.phone`, phone, { shouldDirty: true })

    // Brand-new: baseline is blank so resetting will clear the form
    baselineContactRef.current = {
      id: undefined,
      firstName: "",
      lastName: "",
      email: "",
      phone: "",
    }
    baselineTypeIdRef.current = null
    originalIdRef.current = null
    setSearchTerm("")
  }

  const resetToBaseline = () => {
    const b = baselineContactRef.current
    if (!b) return

    setValue(`contacts.${idx}.contact.id`, b.id)
    setValue(`contacts.${idx}.contact.firstName`, b.firstName ?? "")
    setValue(`contacts.${idx}.contact.lastName`, b.lastName ?? "")
    setValue(`contacts.${idx}.contact.email`, b.email ?? "")
    setValue(`contacts.${idx}.contact.phone`, b.phone ?? "")
    setValue(`contacts.${idx}.contactType.id`, baselineTypeIdRef.current ?? 0)
    if (!baselineTypeIdRef.current) {
      setValue(`contacts.${idx}.contactType.name`, "")
    }
  }

  // Edits & status
  const editableContactFields = [
    "firstName",
    "lastName",
    "email",
    "phone",
  ] as const
  const baselineContact = baselineContactRef.current

  const hasFieldEdits =
    !!baselineContact &&
    !!contact &&
    editableContactFields.some(
      (key) => (contact[key] ?? "") !== (baselineContact[key] ?? "")
    )

  const contactTypeChanged = (typeId ?? 0) !== (baselineTypeIdRef.current ?? 0)

  const hasAnyEdits = hasFieldEdits || contactTypeChanged

  const id = contact?.id ?? null
  const originalContactId = originalIdRef.current
  const isNew = !id
  const isExistingContact = !!originalContactId && id === originalContactId
  const isNewToProject = !!id && !originalContactId

  const hasChanges = (isExistingContact || isNewToProject) && hasAnyEdits

  return (
    <div className="bg-page relative my-4 rounded-lg p-4">
      <RecordStatusPills
        isNew={isNew}
        isNewToProject={isNewToProject}
        hasChanges={hasChanges}
        showPills={showContactForm}
      />

      {!showContactForm ? (
        <ContactSearch
          idx={idx}
          searchTerm={searchTerm}
          onSearchChange={handleSearchChange}
          onSelectContact={applyExistingContactById}
          onCreateNew={createNewContact}
          options={contactOptions}
          loading={loading}
          selectedContactId={contact?.id ?? null}
        />
      ) : (
        <ContactFormFields
          idx={idx}
          register={register}
          contactErrors={contactErrors}
        />
      )}

      <div className="flex w-full items-start gap-2">
        <FloatingLabelSelect
          id={`contacts.${idx}.contactTypeId`}
          name={`contacts.${idx}.contactType.id`}
          labelText="Contact Type"
          placeholder="Select contact type"
          rules={{
            required: "Contact type is required",
            validate: (v) => {
              const n = typeof v === "string" ? Number.parseFloat(v) : v
              return (
                (Number.isFinite(n) && (n as number) > 0) ||
                "Select a valid contact type"
              )
            },
          }}
          parentClassName="w-full"
          parser={(v) => Number.parseFloat(v)}
          control={control}
          options={contactTypeOptions}
          background="page"
        />

        {showContactForm && hasChanges && (
          <Button
            type="button"
            className="mt-3"
            onClick={resetToBaseline}
            title="Reset contact changes"
            aria-label="Reset contact changes">
            <TbRefresh className="h-4 w-4" />
          </Button>
        )}

        <Button
          type="button"
          className="mt-3"
          onClick={onRemove}
          title="Remove contact"
          aria-label="Remove contact">
          Remove
        </Button>
      </div>
    </div>
  )
}
