import React, { useState, useEffect } from 'react';
import { Upload, CheckCircle2, AlertTriangle, Plus, Trash2, Save, FileText, Loader2, Sparkles } from 'lucide-react';
import { profileApi, matchApi } from '../services/api';
import { useToast } from '../context/ToastContext';

const toComma = (arr) => (Array.isArray(arr) ? arr.join(', ') : arr || '');
const fromComma = (str) =>
  (str || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);

export default function ProfilePage() {
  const { showToast } = useToast();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [completionPct, setCompletionPct] = useState(0);
  const [resumeFilename, setResumeFilename] = useState('');
  const [parsedSuggestions, setParsedSuggestions] = useState(null);

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    college: '',
    degree: '',
    branch: '',
    graduationYear: '',
    skillsText: '',
    languagesText: '',
    frameworksText: '',
    previousCompanies: '',
    internships: '',
    workExperience: '',
    interests: '',
    rolesText: '',
    citiesText: '',
    industriesText: '',
    bio: '',
    educations: [],
    projects: [],
  });

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    setLoading(true);
    try {
      const res = await profileApi.get();
      const p = res.data;
      setCompletionPct(p.profileCompletionPct || 0);
      setResumeFilename(p.resumeFilename || '');
      setForm({
        fullName: p.fullName || '',
        email: p.email || '',
        college: p.college || '',
        degree: p.degree || '',
        branch: p.branch || '',
        graduationYear: p.graduationYear || '',
        skillsText: toComma(p.skills),
        languagesText: toComma(p.programmingLanguages),
        frameworksText: toComma(p.frameworks),
        previousCompanies: p.previousCompanies || '',
        internships: p.internships || '',
        workExperience: p.workExperience || '',
        interests: p.interests || '',
        rolesText: toComma(p.preferredJobRoles),
        citiesText: toComma(p.preferredCities),
        industriesText: toComma(p.preferredIndustries),
        bio: p.bio || '',
        educations: p.educations || [],
        projects: p.projects || [],
      });
    } catch {
      showToast('Failed to load profile', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleResumeUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      const res = await profileApi.uploadResume(file);
      setParsedSuggestions(res.data);
      setResumeFilename(res.data.filename);
      showToast('Resume parsed! Please review the extracted suggestions before saving.', 'info');
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to parse PDF resume', 'error');
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const applySuggestionsToForm = () => {
    if (!parsedSuggestions) return;
    setForm((prev) => ({
      ...prev,
      college: parsedSuggestions.suggestedCollege || prev.college,
      degree: parsedSuggestions.suggestedDegree || prev.degree,
      branch: parsedSuggestions.suggestedBranch || prev.branch,
      graduationYear: parsedSuggestions.suggestedGraduationYear || prev.graduationYear,
      skillsText: parsedSuggestions.suggestedSkills?.length ? parsedSuggestions.suggestedSkills.join(', ') : prev.skillsText,
      languagesText: parsedSuggestions.suggestedProgrammingLanguages?.length
        ? parsedSuggestions.suggestedProgrammingLanguages.join(', ')
        : prev.languagesText,
      frameworksText: parsedSuggestions.suggestedFrameworks?.length
        ? parsedSuggestions.suggestedFrameworks.join(', ')
        : prev.frameworksText,
      previousCompanies: parsedSuggestions.suggestedPreviousCompanies || prev.previousCompanies,
      internships: parsedSuggestions.suggestedInternships || prev.internships,
      workExperience: parsedSuggestions.suggestedWorkExperience || prev.workExperience,
      projects: parsedSuggestions.suggestedProjects?.length ? parsedSuggestions.suggestedProjects : prev.projects,
    }));
    showToast('Suggestions copied into editor. Review any uncertain fields and click Save Approved Profile.', 'success');
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        fullName: form.fullName,
        college: form.college,
        degree: form.degree,
        branch: form.branch,
        graduationYear: form.graduationYear ? Number(form.graduationYear) : null,
        skills: fromComma(form.skillsText),
        programmingLanguages: fromComma(form.languagesText),
        frameworks: fromComma(form.frameworksText),
        previousCompanies: form.previousCompanies,
        internships: form.internships,
        workExperience: form.workExperience,
        interests: form.interests,
        preferredJobRoles: fromComma(form.rolesText),
        preferredCities: fromComma(form.citiesText),
        preferredIndustries: fromComma(form.industriesText),
        bio: form.bio,
        educations: form.educations,
        projects: form.projects,
      };
      const res = await profileApi.update(payload);
      setCompletionPct(res.data.profileCompletionPct);
      setParsedSuggestions(null);
      // Trigger background match recalculation
      matchApi.list(true).catch(() => {});
      showToast('Profile saved and founder match scores updated!', 'success');
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to save profile', 'error');
    } finally {
      setSaving(false);
    }
  };

  const addProject = () => {
    setForm((prev) => ({
      ...prev,
      projects: [...prev.projects, { title: '', description: '', technologies: '', projectUrl: '', duration: '', sourceType: 'MANUAL' }],
    }));
  };

  const updateProject = (idx, field, val) => {
    setForm((prev) => ({
      ...prev,
      projects: prev.projects.map((p, i) => (i === idx ? { ...p, [field]: val } : p)),
    }));
  };

  const removeProject = (idx) => {
    setForm((prev) => ({ ...prev, projects: prev.projects.filter((_, i) => i !== idx) }));
  };

  if (loading) {
    return <div className="card-surface p-8 animate-pulse h-96" />;
  }

  return (
    <div className="space-y-6">
      {/* Header & Completion Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Tell us about yourself</h1>
          <p className="text-sm text-slate-500 mt-1">
            Upload your CV or complete your background manually to unlock explainable founder matching.
          </p>
        </div>
        <div className="card-surface px-4 py-3 min-w-[240px]">
          <div className="flex items-center justify-between text-xs font-semibold mb-1.5">
            <span className="text-slate-600">Profile Completion</span>
            <span className="text-brand-600">{completionPct}%</span>
          </div>
          <div className="h-2 w-full rounded-full bg-slate-100 overflow-hidden">
            <div
              className="h-full rounded-full bg-gradient-to-r from-brand-500 to-indigo-500 transition-all duration-500"
              style={{ width: `${completionPct}%` }}
            />
          </div>
        </div>
      </div>

      {/* PDF Resume Upload */}
      <div className="card-surface p-6">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-start gap-3.5">
            <div className="h-11 w-11 rounded-xl bg-brand-50 text-brand-500 flex items-center justify-center shrink-0">
              <FileText className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-base font-semibold text-navy-900">Upload CV / Resume (PDF)</h2>
              <p className="text-xs text-slate-500 mt-0.5">
                Extracted via Apache PDFBox. Uncertain fields are flagged for your review before saving.
              </p>
              {resumeFilename && (
                <div className="text-xs font-medium text-emerald-700 mt-1 flex items-center gap-1">
                  <CheckCircle2 className="h-3.5 w-3.5" /> Last uploaded: {resumeFilename}
                </div>
              )}
            </div>
          </div>

          <label className="btn-secondary cursor-pointer shrink-0">
            {uploading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Upload className="h-4 w-4" />}
            <span>{uploading ? 'Parsing PDF...' : 'Choose PDF File'}</span>
            <input type="file" accept="application/pdf,.pdf" className="hidden" onChange={handleResumeUpload} disabled={uploading} />
          </label>
        </div>

        {/* Review Banner for Extracted Suggestions */}
        {parsedSuggestions && (
          <div className="mt-5 rounded-2xl border border-amber-200 bg-amber-50/70 p-5 space-y-4">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
              <div className="flex items-start gap-2.5">
                <AlertTriangle className="h-5 w-5 text-amber-600 shrink-0 mt-0.5" />
                <div>
                  <h3 className="text-sm font-semibold text-amber-900">Review Extracted Resume Suggestions</h3>
                  <p className="text-xs text-amber-800 mt-0.5">{parsedSuggestions.reviewNotice}</p>
                </div>
              </div>
              <button type="button" onClick={applySuggestionsToForm} className="btn-primary text-xs py-2 shrink-0">
                <Sparkles className="h-3.5 w-3.5" /> Load Suggestions into Form
              </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-3 text-xs bg-white rounded-xl p-4 border border-amber-100">
              <div>
                <span className="font-semibold text-slate-600">College:</span>{' '}
                <span className="text-navy-900">{parsedSuggestions.suggestedCollege || 'Not detected'}</span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">Degree / Year:</span>{' '}
                <span className="text-navy-900">
                  {parsedSuggestions.suggestedDegree || '—'} {parsedSuggestions.suggestedGraduationYear || ''}
                </span>
              </div>
              <div>
                <span className="font-semibold text-slate-600">Languages:</span>{' '}
                <span className="text-navy-900">{parsedSuggestions.suggestedProgrammingLanguages?.join(', ') || 'None detected'}</span>
              </div>
              <div className="md:col-span-3">
                <span className="font-semibold text-slate-600">Skills Detected:</span>{' '}
                <span className="text-navy-900">{parsedSuggestions.suggestedSkills?.join(', ') || 'None detected'}</span>
              </div>
              {parsedSuggestions.uncertainFields?.length > 0 && (
                <div className="md:col-span-3 text-amber-700">
                  <span className="font-semibold">Fields requiring verification:</span>{' '}
                  {parsedSuggestions.uncertainFields.join(', ')}
                </div>
              )}
            </div>
          </div>
        )}
      </div>

      {/* Manual / Approved Profile Form */}
      <form onSubmit={handleSave} className="space-y-6">
        <div className="card-surface p-6 space-y-5">
          <h2 className="text-base font-semibold text-navy-900 border-b border-slate-100 pb-3">
            Personal & Academic Background
          </h2>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Full Name *</label>
              <input className="input-field" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Verified Account Email</label>
              <input className="input-field bg-slate-50 text-slate-500" disabled value={form.email} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">College / University</label>
              <input className="input-field" placeholder="e.g., NIT Surathkal / IIIT Hyderabad" value={form.college} onChange={(e) => setForm({ ...form, college: e.target.value })} />
            </div>
            <div className="grid grid-cols-3 gap-3">
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1.5">Degree</label>
                <input className="input-field" placeholder="B.Tech" value={form.degree} onChange={(e) => setForm({ ...form, degree: e.target.value })} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1.5">Branch</label>
                <input className="input-field" placeholder="CSE" value={form.branch} onChange={(e) => setForm({ ...form, branch: e.target.value })} />
              </div>
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1.5">Grad Year</label>
                <input type="number" className="input-field" placeholder="2026" value={form.graduationYear} onChange={(e) => setForm({ ...form, graduationYear: e.target.value })} />
              </div>
            </div>
          </div>
        </div>

        <div className="card-surface p-6 space-y-5">
          <h2 className="text-base font-semibold text-navy-900 border-b border-slate-100 pb-3">
            Skills, Experience & Career Preferences
          </h2>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Skills (comma-separated)</label>
              <input className="input-field" placeholder="MySQL, Docker, AWS, System Design" value={form.skillsText} onChange={(e) => setForm({ ...form, skillsText: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Programming Languages</label>
              <input className="input-field" placeholder="Java, Python, JavaScript" value={form.languagesText} onChange={(e) => setForm({ ...form, languagesText: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Frameworks</label>
              <input className="input-field" placeholder="Spring Boot, React, Node.js" value={form.frameworksText} onChange={(e) => setForm({ ...form, frameworksText: e.target.value })} />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Preferred Job Roles</label>
              <input className="input-field" placeholder="Backend Engineer, Full Stack Developer" value={form.rolesText} onChange={(e) => setForm({ ...form, rolesText: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Preferred Cities</label>
              <input className="input-field" placeholder="Bengaluru, Mumbai, Pune" value={form.citiesText} onChange={(e) => setForm({ ...form, citiesText: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Preferred Industries</label>
              <input className="input-field" placeholder="FinTech, SaaS, AI, Developer Tools" value={form.industriesText} onChange={(e) => setForm({ ...form, industriesText: e.target.value })} />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Previous Companies</label>
              <input className="input-field" placeholder="Companies worked or interned at" value={form.previousCompanies} onChange={(e) => setForm({ ...form, previousCompanies: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Interests</label>
              <input className="input-field" placeholder="Distributed systems, developer tooling, payments" value={form.interests} onChange={(e) => setForm({ ...form, interests: e.target.value })} />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Internships</label>
              <textarea rows={3} className="input-field" placeholder="Summarize your internships..." value={form.internships} onChange={(e) => setForm({ ...form, internships: e.target.value })} />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Work Experience</label>
              <textarea rows={3} className="input-field" placeholder="Summarize full-time or freelance experience..." value={form.workExperience} onChange={(e) => setForm({ ...form, workExperience: e.target.value })} />
            </div>
          </div>
        </div>

        {/* Projects */}
        <div className="card-surface p-6 space-y-4">
          <div className="flex items-center justify-between border-b border-slate-100 pb-3">
            <div>
              <h2 className="text-base font-semibold text-navy-900">Projects</h2>
              <p className="text-xs text-slate-500">Used for project relevance matching (20% weight) and email personalization.</p>
            </div>
            <button type="button" onClick={addProject} className="btn-secondary text-xs py-2">
              <Plus className="h-4 w-4" /> Add Project
            </button>
          </div>

          {form.projects.length === 0 ? (
            <div className="text-sm text-slate-500 py-4 text-center">
              No projects added yet. Click "Add Project" to showcase your technical work.
            </div>
          ) : (
            <div className="space-y-4">
              {form.projects.map((proj, idx) => (
                <div key={idx} className="rounded-xl border border-slate-200 p-4 space-y-3 bg-slate-50/50">
                  <div className="flex items-center justify-between gap-3">
                    <input
                      className="input-field font-medium"
                      placeholder="Project Title"
                      value={proj.title || ''}
                      onChange={(e) => updateProject(idx, 'title', e.target.value)}
                    />
                    <button type="button" onClick={() => removeProject(idx)} className="p-2 text-slate-400 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    <input
                      className="input-field"
                      placeholder="Technologies (e.g., Java, Spring Boot, React)"
                      value={proj.technologies || ''}
                      onChange={(e) => updateProject(idx, 'technologies', e.target.value)}
                    />
                    <input
                      className="input-field"
                      placeholder="Project URL (optional)"
                      value={proj.projectUrl || ''}
                      onChange={(e) => updateProject(idx, 'projectUrl', e.target.value)}
                    />
                  </div>
                  <textarea
                    rows={2}
                    className="input-field"
                    placeholder="Short description of what you built and the impact..."
                    value={proj.description || ''}
                    onChange={(e) => updateProject(idx, 'description', e.target.value)}
                  />
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="flex justify-end">
          <button type="submit" disabled={saving} className="btn-primary px-6">
            {saving ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
            {saving ? 'Saving Profile...' : 'Save Approved Profile'}
          </button>
        </div>
      </form>
    </div>
  );
}
